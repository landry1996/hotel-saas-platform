# Backend Technical Guide

---

## Package organization

The root package for all Java code is `com.toltect.hotelplatform`. Every module appends its short name:

```
com.toltect.hotelplatform.guest        # guest-management
com.toltect.hotelplatform.booking      # booking-management
com.toltect.hotelplatform.billing      # billing-management
com.toltect.hotelplatform.identity     # identity-access
com.toltect.hotelplatform.technical    # technical-foundation
com.toltect.hotelplatform.workflow     # workflow-management
```

Within each module, the package hierarchy mirrors the hexagonal layers:

```
com.toltect.hotelplatform.guest/
    domain/
        model/          Guest, GuestStatus (enum)
        valueobject/    GuestId, EmailAddress, PhoneNumber
        event/          GuestRegisteredEvent, GuestUpdatedEvent
        port/
            in/         RegisterGuestUseCase, UpdateGuestUseCase, GuestLookupUseCase
            out/        LoadGuestPort, SaveGuestPort
    application/
        command/        RegisterGuestCommand, UpdateGuestCommand
        dto/            GuestDto, GuestSummaryDto
        mapper/         GuestMapper (MapStruct)
        service/        GuestApplicationService
    infrastructure/
        web/            GuestController
        persistence/
            entity/     ClientJpaEntity
            repository/ ClientJpaRepository
        config/         GuestModuleConfiguration
```

---

## Ports and adapters in practice

### Port/in — use case interface

Every business operation is defined as an interface in `domain/port/in`. Application services implement these interfaces.

```java
// domain/port/in/RegisterGuestUseCase.java
public interface RegisterGuestUseCase {
    GuestDto register(RegisterGuestCommand command);
}
```

### Port/out — repository contract

The domain defines what data access it needs, without knowing about JPA.

```java
// domain/port/out/SaveGuestPort.java
public interface SaveGuestPort {
    Guest save(Guest guest);
}

// domain/port/out/LoadGuestPort.java
public interface LoadGuestPort {
    Optional<Guest> findById(GuestId id);
    Optional<Guest> findByEmail(EmailAddress email);
}
```

### Application service — orchestration

The application service coordinates the use case: validate input, call domain logic, persist, publish events.

```java
// application/service/GuestApplicationService.java
@Service
@Transactional
public class GuestApplicationService implements RegisterGuestUseCase, UpdateGuestUseCase {

    private final SaveGuestPort saveGuestPort;
    private final LoadGuestPort loadGuestPort;
    private final GuestMapper guestMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public GuestDto register(RegisterGuestCommand command) {
        // 1. Validate business rules (no duplicate email)
        loadGuestPort.findByEmail(new EmailAddress(command.email()))
                     .ifPresent(g -> { throw new GuestAlreadyExistsException(); });
        // 2. Create domain aggregate
        Guest guest = Guest.register(command.firstName(), command.lastName(), command.email());
        // 3. Persist
        Guest saved = saveGuestPort.save(guest);
        // 4. Publish domain event
        eventPublisher.publishEvent(new GuestRegisteredEvent(saved.getId()));
        // 5. Return DTO
        return guestMapper.toDto(saved);
    }
}
```

### Infrastructure adapter — JPA repository

```java
// infrastructure/persistence/repository/ClientJpaRepository.java
@Repository
public class ClientJpaRepository implements SaveGuestPort, LoadGuestPort {

    private final ClientJpaEntityRepository springDataRepo;
    private final GuestPersistenceMapper mapper;

    @Override
    public Guest save(Guest guest) {
        ClientJpaEntity entity = mapper.toEntity(guest);
        return mapper.toDomain(springDataRepo.save(entity));
    }

    @Override
    public Optional<Guest> findById(GuestId id) {
        return springDataRepo.findById(id.value()).map(mapper::toDomain);
    }
}
```

### REST controller

Controllers are thin — they translate HTTP to commands and delegate to use cases.

```java
// infrastructure/web/GuestController.java
@RestController
@RequestMapping("/api/guests")
public class GuestController {

    private final RegisterGuestUseCase registerGuest;
    private final GuestLookupUseCase guestLookup;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GuestDto register(@RequestBody @Valid RegisterGuestRequest request) {
        return registerGuest.register(new RegisterGuestCommand(
                request.firstName(), request.lastName(), request.email()));
    }

    @GetMapping("/{id}")
    public GuestDto findById(@PathVariable UUID id) {
        return guestLookup.findById(GuestId.of(id));
    }
}
```

---

## MapStruct mappers

All object mapping between layers is done by **MapStruct** — a compile-time annotation processor that generates type-safe mapper implementations. No reflection at runtime.

```java
@Mapper(componentModel = "spring")
public interface GuestMapper {
    GuestDto toDto(Guest guest);
    Guest toDomain(RegisterGuestCommand command);
}

@Mapper(componentModel = "spring")
public interface GuestPersistenceMapper {
    ClientJpaEntity toEntity(Guest guest);
    Guest toDomain(ClientJpaEntity entity);
}
```

MapStruct verifies at compile time that all fields are mapped. Unmapped fields produce a build warning.

---

## CQRS commands and queries

**Commands** are immutable Java records representing a write intent:

```java
public record RegisterGuestCommand(
    String firstName,
    String lastName,
    String email
) {}
```

**Queries** follow the same pattern for reads:

```java
public record FindAvailableRoomsQuery(
    LocalDate checkIn,
    LocalDate checkOut,
    RoomType roomType,
    int adults
) {}
```

Commands are created in the controller from the incoming HTTP request body, and passed directly to the application service. They never cross module boundaries — only DTOs are returned across modules.

---

## Transaction management

Transactions are declared at the **application service level**, not in controllers or repositories.

```java
@Service
@Transactional          // default: READ_WRITE, REQUIRED propagation
public class BillingApplicationService implements CreateInvoiceUseCase {

    @Transactional(readOnly = true)   // override for read operations
    public InvoiceDto findById(InvoiceId id) { ... }
}
```

Rules:
- `@Transactional` on application services only
- `readOnly = true` for all query methods (allows Hibernate optimizations)
- Domain and infrastructure layers have no transaction annotations
- The outbox pattern ensures notifications are sent only after the transaction commits

---

## Security

### JWT token structure

```json
{
  "sub": "user-uuid",
  "iss": "hotel-saas-platform",
  "roles": ["HOTEL_MANAGER", "FRONT_DESK"],
  "tenant": "royal-palm",
  "exp": 1234567890
}
```

The `tenant` claim is used by `JwtTenantResolver` as a fallback when no domain or header resolves the tenant.

### Filter chain order

```
1. TenantResolutionFilter      (order: -200)
   → resolves tenant from domain/header/JWT
   → sets TenantContextHolder
   → sets MDC: tenant_code, tenant_schema, request_id

2. JwtAuthenticationFilter     (before UsernamePasswordAuthenticationFilter)
   → extracts "Bearer <token>" from Authorization header
   → validates signature and expiry via JwtTokenService
   → populates SecurityContext with JwtPrincipal

3. Spring Security AuthorizationFilter
   → checks authenticated() for protected endpoints
   → checks role/attribute conditions where declared
```

### Publicly accessible endpoints

```
/actuator/**           → health checks, metrics
/v3/api-docs/**        → OpenAPI spec
/swagger-ui/**         → Swagger UI
/api/platform/auth/**  → login / token issuance
```

All other endpoints require a valid JWT.

### Role-based authorization (RBAC)

Roles are stored in the JWT and validated by Spring Security method-level annotations:

```java
@PreAuthorize("hasRole('HOTEL_MANAGER')")
public void closePeriod(ClosePeriodCommand command) { ... }
```

### Attribute-based authorization (ABAC)

Tenant-scoped resources are additionally validated against the authenticated user's tenant:

```java
// Ensures that the requesting user belongs to the same tenant as the resource
if (!authContext.tenantCode().equals(reservation.tenantCode())) {
    throw new AccessDeniedException("Cross-tenant access forbidden");
}
```

### TOTP 2FA (identity-access)

The `identity-access` module supports TOTP-based 2FA:
- QR code generation using **Google ZXing** (version managed in root pom)
- TOTP validation at login
- Session management with short-lived tokens

---

## Domain events

Domain events are plain Spring `ApplicationEvent` subclasses. They are published synchronously in the same transaction (for auditability), then processed by async listeners.

```java
// Publishing (in application service)
eventPublisher.publishEvent(new ReservationCreatedEvent(reservation.getId(), tenantCode));

// Listening (in another module)
@Component
public class ReservationNotificationListener {

    @EventListener
    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onReservationCreated(ReservationCreatedEvent event) {
        // Queue notification outbox entry
    }
}
```

`@Async` uses virtual threads (configured globally via `spring.threads.virtual.enabled=true`). `TenantAwareTaskDecorator` copies the `TenantContextHolder` to the new thread before execution.

---

## Multi-tenancy internals

### Hibernate schema switching

`CurrentTenantIdentifierResolver` returns the schema name for the active tenant:

```java
@Component
public class TenantSchemaResolver implements CurrentTenantIdentifierResolver<String> {

    @Override
    public String resolveCurrentTenantIdentifier() {
        return TenantContextHolder.getRequiredContext().schemaName();
        // e.g. "htl_royal_palm"
    }
}
```

Hibernate translates this to a PostgreSQL `SET search_path = htl_royal_palm` at the start of each connection, meaning all queries run against the correct tenant schema transparently.

### TenantContextHolder

```java
// Set by TenantResolutionFilter at the start of every request
TenantContextHolder.set(new TenantContext("royal-palm", "htl_royal_palm"));

// Read by any code in the request thread
TenantContext ctx = TenantContextHolder.getRequiredContext();

// Cleared by TenantResolutionFilter after the response is sent
TenantContextHolder.clear();
```

---

## Error handling

Spring Boot's `@RestControllerAdvice` (or `ProblemDetail` / RFC 9457) handles exceptions globally:

- `EntityNotFoundException` → HTTP 404
- `BusinessRuleViolationException` → HTTP 422 (Unprocessable Entity)
- `AccessDeniedException` → HTTP 403
- `TenantNotFoundException` → HTTP 400
- Validation errors (`@Valid`) → HTTP 400 with field details

Domain exceptions extend `HotelPlatformException` from `shared-kernel`, which carries a machine-readable error code alongside the message.

---

## Virtual threads

Java 21 virtual threads are enabled globally:

```yaml
spring:
  threads:
    virtual:
      enabled: true
```

This means every Spring MVC request handler and `@Async` method runs on a virtual thread. Virtual threads are extremely cheap to create and block — no thread pool tuning needed for I/O-bound operations (database queries, HTTP calls to Twilio/WhatsApp).

---

## OpenAPI / Swagger

The full API is documented via SpringDoc OpenAPI 3:

```
GET /swagger-ui.html    → Interactive Swagger UI
GET /v3/api-docs        → OpenAPI JSON spec
```

All controllers use `@Tag`, `@Operation`, and `@ApiResponse` annotations to produce accurate, tenant-aware documentation.
