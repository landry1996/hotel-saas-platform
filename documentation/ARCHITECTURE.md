# Architecture

---

## Overview

Hotel SaaS Platform is a **modular monolith** built on **hexagonal architecture** (also known as Ports & Adapters). It runs as a single deployable Spring Boot JAR, but is internally structured as 27 independent Maven modules — each owning its own domain model, business logic, and data access layer.

This gives the best of both worlds: the **simplicity of a monolith** (single deployment, no network overhead between modules) with the **discipline of microservices** (clear module boundaries, explicit APIs between modules, independent testability).

---

## Module dependency graph

Dependencies flow strictly bottom-up. No module can depend on a module above it.

```
shared-kernel
    └── technical-foundation
            └── platform-core
                    └── identity-access
                            └── [domain modules]
                                    └── hotel-boot-app
```

### Infrastructure modules

| Module | Role |
|--------|------|
| `shared-kernel` | Common value objects, domain primitives, base exceptions, Money type |
| `technical-foundation` | JWT filter, multi-tenancy filter, Spring Security config, OpenTelemetry, virtual-thread async config |
| `platform-core` | System-level JPA entities: Tenant, PlatformUser, DomainMapping, ProvisioningLog |
| `identity-access` | RBAC, ABAC, 2FA (TOTP/QR), enterprise roles, session management, approval workflows |
| `tenant-provisioning` | Tenant lifecycle management, per-tenant Flyway schema migrations |
| `workflow-management` | Saga orchestration engine (check-in saga, booking cancellation saga, period-closing saga) |

### Domain modules (18)

| Module | Domain responsibility |
|--------|-----------------------|
| `guest-management` | Guest profiles, preferences, lifecycle |
| `booking-management` | Reservations, availability, check-in/check-out, stay management |
| `inventory-management` | Room types, physical inventory, availability calendar |
| `pricing-management` | Rate plans, dynamic pricing strategies |
| `billing-management` | Invoices, payments, accounting entries, folio management |
| `loyalty-management` | Points programs, tier management, rewards redemption |
| `service-ops` | Internal service operations and dispatch |
| `restaurant-management` | F&B orders, table management, menu items |
| `event-management` | Banquet/event bookings, capacity, catering |
| `concierge-management` | Guest requests, external bookings, task tracking |
| `distribution-management` | OTA channel management, rate synchronization, availability push |
| `staff-management` | Staff profiles, shift planning, assignments |
| `finance-management` | Period closing, trial balance, accounting workflows, approval chains |
| `audit-management` | Cross-domain activity audit trail |
| `notification-management` | Email / SMS / WhatsApp dispatch with outbox pattern |
| `revenue-intelligence-management` | RevPAR, occupancy analytics, forecasting |
| `housekeeping-management` | Room status, cleaning tasks, maintenance requests |
| `guest-journey-management` | Pre-arrival, in-stay, post-stay touchpoints, in-room services |
| `guest-intelligence` | Guest analytics, segmentation, behavioral patterns |
| `property-management` | Hotel properties, floors, room configuration |

### Assembly module

`hotel-boot-app` — depends on all modules above. Contains `HotelPlatformApplication`, `application.yml`, and Docker-specific configuration. No business logic lives here.

---

## Hexagonal architecture per module

Every domain module follows an identical internal layout. The outside world (HTTP, database, external APIs) never touches the domain model directly.

```
com.toltect.hotelplatform.<module>/
│
├── domain/                         ← THE CORE (no framework dependencies)
│   ├── model/                      # Aggregate roots, entities, value objects
│   ├── valueobject/                # Domain-specific value types
│   ├── event/                      # Domain events (immutable facts)
│   ├── service/                    # Domain services (stateless business rules)
│   └── port/
│       ├── in/                     # Use case interfaces (what the domain exposes)
│       └── out/                    # Repository/adapter contracts (what the domain needs)
│
├── application/                    ← ORCHESTRATION
│   ├── command/                    # CQRS write commands (immutable records)
│   ├── query/                      # CQRS read queries
│   ├── dto/                        # Request/response DTOs (API-facing)
│   ├── mapper/                     # MapStruct: domain ↔ DTO, domain ↔ JPA entity
│   └── service/                    # Application services — implement port/in interfaces
│                                   # Coordinate: validate → call domain → persist → publish events
│
└── infrastructure/                 ← ADAPTERS (framework-aware)
    ├── web/                        # REST controllers (Spring MVC)
    ├── persistence/
    │   ├── entity/                 # JPA entities (separate from domain model)
    │   └── repository/             # Spring Data repositories (implement port/out)
    ├── config/                     # @Configuration beans, @EnableConfigurationProperties
    └── scheduler/                  # @Scheduled tasks (outbox polling, etc.)
```

### Dependency rule

```
infrastructure → application → domain
                              ↑
                    (never the other way)
```

The domain knows nothing about Spring, JPA, or HTTP. This means the entire domain and application layer can be unit-tested without starting the Spring context.

---

## Multi-tenancy

### Database model

```
PostgreSQL instance
├── platform schema          ← system data (tenants, users, subscriptions)
│   ├── tenants
│   ├── platform_users
│   ├── domain_mappings
│   ├── subscription_plans
│   ├── feature_flags
│   └── provisioning_log
│
├── htl_royal_palm schema    ← tenant-specific data
│   ├── guests
│   ├── reservations
│   ├── invoices
│   └── [all domain tables]
│
└── htl_sunset_mauritius schema
    └── [same structure, isolated data]
```

### Tenant resolution chain

On every HTTP request, the platform resolves the active tenant in this priority order:

```
1. Subdomain / Host header      royal-palm.localtest.me → "royal-palm"
2. X-Tenant-Code header         X-Tenant-Code: royal-palm
3. JWT claim                    token payload: { "tenant": "royal-palm" }
```

The first match wins. Resolution is performed by `TenantResolutionFilter` before any authentication filter runs.

### Runtime propagation

```
HTTP Request
    → TenantResolutionFilter
        → TenantContextHolder.set(tenantContext)  [thread-local]
        → MDC.put("tenant_code", ...)             [log correlation]
        → Hibernate: SET search_path = htl_royal_palm
    → Business logic executes in tenant schema
    → @Async tasks: TenantAwareTaskDecorator copies context to new thread
    → Response
        → TenantContextHolder.clear()
```

`CurrentTenantIdentifierResolver` tells Hibernate which schema to use for each query — this is how one application can query multiple PostgreSQL schemas transparently.

### Tenant provisioning

When a new hotel is onboarded:

1. A `Tenant` record is created in the `platform` schema
2. `TenantSchemaMigrationService` runs Flyway on the new `htl_<code>` schema
3. All domain tables are created from the same migration scripts
4. The tenant is activated and can receive API traffic immediately

---

## Key architecture patterns

### CQRS (Command Query Responsibility Segregation)

Write operations go through **Commands** (e.g., `CreateReservationCommand`), read operations go through **Queries** (e.g., `FindAvailableRoomsQuery`). This separation is enforced at the port level — `port/in` has separate interfaces for commands and queries.

### Outbox pattern (reliable notifications)

Notifications are never sent inline during a business transaction. Instead:

```
Business transaction commits
    → NotificationOutboxEntry saved to DB (same transaction)

Outbox poller (every 15 seconds, batch of 25)
    → Claims unclaimed entries
    → Dispatches to email/SMS/WhatsApp adapter
    → Marks entries as sent
```

This guarantees that a notification is either sent exactly once or retried — it can never be lost due to a transaction rollback.

### Saga pattern (distributed workflows)

Long-running business processes that span multiple modules are implemented as **Sagas** in `workflow-management`. A saga is a sequence of steps with compensation logic if any step fails.

Implemented sagas:

| Saga | Steps |
|------|-------|
| `CheckInSaga` | Issue invoice → Earn loyalty points → Send check-in notification → Audit |
| `BookingCancellationSaga` | Cancel booking → Refund payment → Revoke points → Send notification → Audit |
| `PeriodClosingSaga` | Validate invoices → Start closing → Execute closing → Generate trial balance → Notify → Audit |

`SagaTriggerListener` listens to domain events and starts the appropriate saga. `CompensationAlertListener` handles rollback notifications when a saga step fails.

### Domain events

Modules communicate asynchronously through domain events. An application service publishes an event (`GuestCheckedInEvent`), and listeners in other modules react (e.g., `workflow-management` triggers the check-in saga, `audit-management` records the activity, `loyalty-management` credits points).

No module imports another module's classes directly — only `shared-kernel` types cross boundaries.

---

## Data flow: reservation creation

```
HTTP POST /api/bookings/reservations
    │
    ↓ BookingController (infrastructure/web)
    │   Validates DTO, extracts tenant from context
    │
    ↓ CreateReservationUseCase (port/in)
    │   Implemented by BookingApplicationService
    │
    ↓ BookingApplicationService (application/service)
    │   1. Load guest via GuestLookupUseCase
    │   2. Check room availability via InventoryPort
    │   3. Calculate rate via PricingPort
    │   4. Create Reservation aggregate (domain/model)
    │   5. Save via SaveReservationPort
    │   6. Publish ReservationCreatedEvent
    │
    ↓ ReservationJpaRepository (infrastructure/persistence)
    │   Maps domain → JPA entity → INSERT into htl_<tenant>.reservations
    │
    ↓ Spring ApplicationEvent → async listeners
        → NotificationService: queue booking confirmation outbox entry
        → AuditService: record audit trail
        → WorkflowService: no saga needed at booking time
```

---

## Security architecture

```
                    ┌─────────────────────────────────┐
                    │         Spring Security          │
                    │                                  │
Request             │  TenantResolutionFilter          │
────────────────►  │  JwtAuthenticationFilter         │
                    │  AuthorizationFilter (RBAC/ABAC) │
                    └─────────────────────────────────┘
                                    │
                                    ▼
                           Business Logic
                        (tenant-scoped, authenticated)
```

- **Stateless**: no HTTP session, JWT on every request
- **RBAC**: role-based permission checks via `identity-access`
- **ABAC**: attribute-based checks (e.g., "can this manager access this hotel?")
- **2FA**: TOTP via Google ZXing QR code generation
- **Approval workflows**: sensitive operations (e.g., financial period close) require multi-user approval chains
