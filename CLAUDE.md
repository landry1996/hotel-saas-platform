# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run Commands

```bash
# Build and run all tests
mvn clean verify

# Build without tests
mvn clean package -DskipTests

# Run a specific test class
mvn test -pl guest-management -Dtest=GuestApplicationServiceTest

# Run tests in a specific module
mvn test -pl billing-management

# Start full stack (app + PostgreSQL + observability)
podman compose -f docker/docker-compose.full-stack.yml up -d

# Start observability stack only (when running app locally)
podman compose -f docker/docker-compose.observability.yml up -d

# Build image
podman build -t hotel-saas-platform -f docker/Dockerfile .
```

The application starts on port **8080**. Grafana is available on port **3000**.

## Architecture

**Modular monolith** — Spring Boot 4.0.5, Java 21, 21 Maven modules, assembled into a single JAR via `hotel-boot-app`.

### Module Dependency Order (bottom → top)

```
shared-kernel
  → technical-foundation
    → platform-core
      → identity-access
        → [domain modules: guest, booking, inventory, billing, pricing, loyalty,
           service-ops, restaurant, event, concierge, finance, audit,
           distribution, notification, staff, tenant-provisioning]
          → hotel-boot-app
```

### Hexagonal Architecture Per Module

Every domain module follows this package layout under `com.toltect.hotelplatform.<module>/`:

```
domain/
  model/          # Aggregate roots, entities
  valueobject/
  event/          # Domain events
  service/        # Domain services
  port/in/        # Use case interfaces (driven side)
  port/out/       # Repository/adapter contracts (driving side)
application/
  command/        # CQRS write side
  query/          # CQRS read side
  dto/            # Request/response DTOs
  mapper/         # MapStruct mappers (generate via @Mapper)
  service/        # Application services implementing port/in
infrastructure/
  web/            # REST controllers
  persistence/
    entity/       # JPA entities (separate from domain model)
    repository/   # Spring Data repositories (implements port/out)
  config/         # Spring @Configuration beans
  scheduler/      # @Scheduled tasks
```

### Multi-Tenancy

- **Database model**: `platform` schema for system data + `htl_<tenant_code>` schema per hotel tenant
- **Tenant resolution chain**: domain → `X-Tenant-Code` header → JWT claim (first match wins)
- **Runtime propagation**: `TenantContextHolder` (thread-local) + MDC; `TenantAwareTaskDecorator` wraps `@Async` tasks
- **Hibernate integration**: `CurrentTenantIdentifierResolver` sets PostgreSQL `search_path` per request
- All tenant-scoped JPA entities live in their module's `infrastructure/persistence/entity/` — the `platform` schema entities live in `platform-core`

### Key Infrastructure Modules

| Module | Responsibility |
|--------|----------------|
| `shared-kernel` | Common value objects, domain primitives, base exceptions |
| `technical-foundation` | Multi-tenancy filter, JWT, virtual-thread async, OpenTelemetry, security |
| `platform-core` | Tenant/user/domain JPA entities, provisioning log, platform auth endpoint |
| `identity-access` | RBAC, ABAC, approval workflows, enterprise roles |
| `tenant-provisioning` | Tenant lifecycle, Flyway migrations per schema |

### Database & Migrations

- **PostgreSQL 17** only
- **Flyway** manages schema migrations; platform migrations live in `tenant-provisioning`
- **Hibernate DDL**: `validate` — schema must already exist before startup
- JPA entities (`@Entity`) are separate from domain model objects; MapStruct bridges them

### Observability Stack

OpenTelemetry (100% trace sampling) → OTel Collector → Tempo (traces) / Prometheus (metrics) / Loki (logs) → Grafana dashboards.

Outbox pattern for async notifications: 15-second polling, 25-item batches.

### REST API

- All endpoints under `/api/`
- Platform auth: `POST /api/platform/auth/token`
- OpenAPI/Swagger enabled (springdoc 2.8.9): `/swagger-ui.html`
- Tenant context is resolved automatically from the request — controllers do not set it manually

## Testing

Integration tests extend `AbstractPostgresContainerTest` (Testcontainers), which spins up a real PostgreSQL 17 container. No mocking of the database layer.

```bash
# Run integration tests (requires Docker)
mvn verify -pl identity-access -Dspring.test.context.cache.maxSize=1
```

## Configuration

`hotel-boot-app/src/main/resources/application.yml` is the single config file. Pre-configured tenants for local dev: `royal-palm` and `sunset-mauritius`.

Virtual threads are enabled globally (`spring.threads.virtual.enabled=true`).
