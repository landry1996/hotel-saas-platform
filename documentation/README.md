# Hotel SaaS Platform

A production-grade, multi-tenant SaaS platform for managing 5-star hotels — built as a **modular monolith** with hexagonal architecture on Java 21 and Spring Boot 4.

---

## What it does

Hotel SaaS Platform lets multiple hotel organizations share a single backend deployment while keeping their data completely isolated. Each hotel ("tenant") gets its own PostgreSQL schema, its own users, its own configuration — and the platform handles everything transparently at the infrastructure level.

### Core functional areas

| Domain | Capabilities |
|--------|-------------|
| **Guest Management** | Guest profiles, preferences, loyalty tiers |
| **Booking & Reservations** | Availability search, reservations, check-in/check-out |
| **Inventory** | Room types, availability calendar |
| **Pricing** | Dynamic rate strategies, seasonal pricing |
| **Billing** | Invoicing, payment processing, accounting entries |
| **Loyalty** | Points programs, tier management, rewards |
| **Restaurant & F&B** | Orders, table management, menus |
| **Events** | Banquet/event bookings, capacity management |
| **Concierge** | Guest requests, service dispatch |
| **Housekeeping** | Room status, maintenance tasks, scheduling |
| **Staff Management** | Staff profiles, shifts, assignments |
| **Finance** | Period closing, trial balance, accounting workflows |
| **Audit** | Full activity traceability across all domains |
| **Notifications** | Email / SMS (Twilio) / WhatsApp dispatch with outbox pattern |
| **Distribution** | Channel management, OTA synchronization |
| **Revenue Intelligence** | RevPAR analytics, occupancy forecasting |
| **Identity & Access** | RBAC + ABAC, TOTP 2FA, enterprise role management |
| **Workflow (Saga)** | Distributed workflows: check-in saga, cancellation saga, period-closing saga |

---

## Technology stack

| Layer | Technology |
|-------|-----------|
| Language | Java 21 (virtual threads) |
| Framework | Spring Boot 4.0.5 |
| Architecture | Modular monolith — hexagonal (ports & adapters) |
| Database | PostgreSQL 17 |
| Migrations | Flyway |
| ORM | Spring Data JPA + Hibernate |
| Mapping | MapStruct |
| Security | Spring Security, JWT (stateless), RBAC/ABAC |
| Messaging | Spring Application Events + Outbox pattern |
| Observability | OpenTelemetry → Prometheus / Grafana / Loki / Tempo |
| API docs | SpringDoc OpenAPI 3 (Swagger UI) |
| Testing | JUnit 5 + Testcontainers (real PostgreSQL) |
| Containerization | Docker / Podman |

---

## Quick start

### Prerequisites

- Java 21 (`JAVA_HOME` pointing to JDK 21)
- Maven 3.9+
- Docker or Podman

### Option 1 — Full stack in containers

```bash
podman compose -f docker/docker-compose.full-stack.yml up -d
```

This starts: the application + PostgreSQL 17 + the full observability stack (Prometheus, Grafana, Loki, Tempo).

| Service | URL |
|---------|-----|
| API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Grafana | http://localhost:3000 |

### Option 2 — App locally, observability in containers

```bash
# 1. Start observability + PostgreSQL
podman compose -f docker/docker-compose.observability.yml up -d

# 2. Run the app
export JAVA_HOME=/path/to/jdk-21
mvn spring-boot:run -pl hotel-boot-app -Dspring-boot.run.profiles=local
```

### Option 3 — Build and run the JAR

```bash
mvn clean package -DskipTests
java -jar hotel-boot-app/target/hotel-saas-platform-*.jar --spring.profiles.active=local
```

---

## Build commands

```bash
# Full build with tests
mvn clean verify

# Build without tests
mvn clean package -DskipTests

# Run a specific test class
mvn test -pl guest-management -Dtest=GuestApplicationServiceTest

# Run tests in a specific module
mvn test -pl billing-management
```

---

## Pre-configured local tenants

| Tenant | Code | Domain | Schema |
|--------|------|--------|--------|
| Royal Palm Hotel | `royal-palm` | royal-palm.localtest.me | `htl_royal_palm` |
| Sunset Mauritius | `sunset-mauritius` | sunset-mauritius.localtest.me | `htl_sunset_mauritius` |

Obtain a JWT token via:

```bash
POST http://localhost:8080/api/platform/auth/token
```

Then pass `X-Tenant-Code: royal-palm` (or the domain) on subsequent requests.

---

## Project structure

```
hotel-saas-platform/
├── shared-kernel/              # Common value objects, exceptions
├── technical-foundation/       # JWT, multi-tenancy filter, security, OTel
├── platform-core/              # Tenant/user/domain JPA entities
├── identity-access/            # RBAC, ABAC, 2FA, sessions
├── tenant-provisioning/        # Tenant lifecycle + Flyway migrations
├── workflow-management/        # Saga orchestration engine
├── [18 domain modules]/        # guest, booking, billing, pricing…
├── hotel-boot-app/             # Spring Boot assembly (single JAR)
├── docker/                     # Dockerfile + docker-compose files
└── documentation/              # This documentation
```

---

## Documentation index

| Document | Audience | Description |
|----------|----------|-------------|
| [ARCHITECTURE.md](ARCHITECTURE.md) | Developers | System design, modules, multi-tenancy |
| [BACKEND_TECHNICAL_GUIDE.md](BACKEND_TECHNICAL_GUIDE.md) | Developers | Code internals, security, transactions |
| [TESTING_GUIDE.md](TESTING_GUIDE.md) | Developers | Test strategy, how to run tests |
| [DEPLOYMENT_GUIDE.md](DEPLOYMENT_GUIDE.md) | DevOps | Docker, env vars, production setup |
| [OBSERVABILITY_GUIDE.md](OBSERVABILITY_GUIDE.md) | DevOps | Metrics, traces, logs, dashboards |
| [DEVELOPER_GUIDE.md](DEVELOPER_GUIDE.md) | Contributors | Conventions, adding a new module |
| [BUSINESS_OVERVIEW.md](BUSINESS_OVERVIEW.md) | Non-technical | What the platform does and why |
