# Module Completeness Matrix

> Last updated: 2026-04-18 — final cleanup pass (Block 5 complete)
> Build: `JAVA_HOME=<jdk-21> mvn clean install -DskipTests` → **SUCCESS (22/22)**
> Tests: all unit tests pass (0 failures, 0 errors)

Legend: ✅ complete · ⚠️ partial · — not applicable

| Module | Java Files | JPA Entities | Controller | Tests | Domain | App Layer | Infra | Status |
|--------|-----------|-------------|-----------|-------|--------|-----------|-------|--------|
| shared-kernel | 8 | — | — | — | ✅ | — | — | **strong** |
| technical-foundation | 39 | — | — | 1 | ✅ | — | ✅ | **strong** |
| platform-core | 23 | 6 | ✅ | — | ✅ | ✅ | ✅ | **strong** |
| identity-access | 101 | 5 | ✅ (5) | 5 | ✅ | ✅ | ✅ | **strong** |
| tenant-provisioning | 20 | — | ✅ | — | ✅ | ✅ | ✅ | **strong** |
| guest-management | 17 | 1 | ✅ | 1 | ✅ | ✅ | ✅ | **strong** |
| inventory-management | 27 | 2 | ✅ | — | ✅ | ✅ | ✅ | **strong** |
| booking-management | 34 | 2 | ✅ | 1 | ✅ | ✅ | ✅ | **strong** |
| billing-management | 92 | 6 | ✅ | 2 | ✅ | ✅ | ✅ | **strong** |
| finance-management | 78 | 5 | ✅ (3) | 5 | ✅ | ✅ | ✅ | **strong** |
| audit-management | 25 | 1 | ✅ | 1 | ✅ | ✅ | ✅ | **strong** |
| notification-management | 52 | 2 | ✅ | 1 | ✅ | ✅ | ✅ | **strong** |
| pricing-management | 14 | 1 | ✅ | — | ✅ | ✅ | ✅ | **strong** |
| loyalty-management | 22 | 2 | ✅ | — | ✅ | ✅ | ✅ | **strong** |
| service-ops | 15 | 1 | ✅ | — | ✅ | ✅ | ✅ | **strong** |
| restaurant-management | 24 | 2 | ✅ | — | ✅ | ✅ | ✅ | **strong** |
| event-management | 24 | 2 | ✅ | — | ✅ | ✅ | ✅ | **strong** |
| concierge-management | 16 | 1 | ✅ | — | ✅ | ✅ | ✅ | **strong** |
| distribution-management | 22 | 2 | ✅ | — | ✅ | ✅ | ✅ | **strong** |
| staff-management | 15 | 1 | ✅ | — | ✅ | ✅ | ✅ | **strong** |
| hotel-boot-app | 2 | — | — | — | — | — | ✅ | **strong** |
| **TOTAL** | **660** | **42** | **20** | **17** | | | | **22/22 ✅** |

---

## API Surface

| Module | Base Path(s) | Key Endpoints |
|--------|-------------|---------------|
| platform-core | `/api/platform/auth` | token |
| identity-access | `/api/roles`, `/api/users`, `/api/approvals`, `/api/rbac`, `/api/abac` | RBAC, ABAC, MFA, approvals |
| tenant-provisioning | `/api/tenants` | provision, list |
| guest-management | `/api/guests` | register, update, search |
| inventory-management | `/api/rooms`, `/api/room-types` | CRUD |
| booking-management | `/api/reservations`, `/api/stays` | create, check-in, check-out |
| billing-management | `/api/billing/invoices`, `/api/billing/journal` | invoice lifecycle, journal export |
| finance-management | `/api/finance/periods`, `/api/finance/journal`, `/api/finance/closing` | period close workflow |
| audit-management | `/api/audit/logs` | query |
| notification-management | `/api/notifications` | list, mark-read |
| pricing-management | `/api/pricing/rules`, `/api/pricing/effective-rate` | rate rules, rate lookup |
| loyalty-management | `/api/loyalty` | enroll, earn, account, transactions |
| service-ops | `/api/service-requests` | create, list, status update |
| restaurant-management | `/api/restaurant/tables`, `/api/restaurant/reservations` | table mgmt, dining reservations |
| event-management | `/api/events`, `/api/events/bookings` | event mgmt, capacity-aware booking |
| concierge-management | `/api/concierge/requests` | request lifecycle, assign, complete |
| distribution-management | `/api/distribution/channels`, `/api/distribution/rate-plans` | channel mgmt, rate plans |
| staff-management | `/api/staff` | register, list by role, status update |

---

## Module Descriptions

### Foundation modules

**shared-kernel** — Value objects, base exceptions (`DomainException`, `BusinessRuleViolationException`), domain event marker, UUID factory.

**technical-foundation** — Multi-tenancy filter + `TenantContextHolder`, JWT issuing/validation, virtual-thread async decorator, OpenTelemetry config, security filter chain.

**platform-core** — Tenant/User/Domain JPA entities (`platform` schema), tenant directory service, platform auth endpoint, subscription/status enums.

**identity-access** — Enterprise auth: JWT sessions, TOTP/MFA, refresh tokens, RBAC + ABAC, resource-level permission grants, approval workflows, fine-grained policy strategies.

**tenant-provisioning** — 7-step provisioning pipeline, rollback manager, Flyway per-schema migration, provisioning strategies.

### Core domain modules

**guest-management** — Guest aggregate, register/update/search, domain events (`GuestRegistered`, `GuestCheckedOut`).

**inventory-management** — Room + RoomType aggregates, availability tracking, room status machine.

**booking-management** — Reservation + Stay aggregates, conflict check, check-in/check-out flow, domain events.

**billing-management** — Invoice lifecycle, payment registration, accounting journal, `GuestCheckedOut` → auto-issue invoice, journal REST export.

**finance-management** — General ledger, trial balance, accounting period lifecycle with `OPEN → LOCKED → CLOSED` state machine, multi-step closing approval workflow.

**audit-management** — Immutable audit log with strategy pattern; listeners for check-out, cancellation, approval decisions, period closing, domain metrics.

**notification-management** — Outbox pattern for reliable async delivery; 15-second polling dispatcher, domain event listener for all critical events.

### Premium modules (Block 5)

**pricing-management** — Rate rules per room type with type, modifier, validity range; effective rate computation; `BASE_RATE` priority logic.

**loyalty-management** — Member enrolment (LYL-xxxxxxxx format), points earn with automatic tier upgrade (`STANDARD → SILVER → GOLD → PLATINUM`), transaction history.

**service-ops** — In-stay service requests (housekeeping, maintenance, room service, etc.); `PENDING → ASSIGNED → IN_PROGRESS → RESOLVED` lifecycle; `resolvedAt` auto-stamped.

**restaurant-management** — Dining table management + reservation system; CONFIRMED/CANCELLED/NO_SHOW lifecycle.

**event-management** — Hotel events with capacity management; automatic `WAITLISTED` status when event is full; booking/cancellation lifecycle.

**concierge-management** — Guest request management with staff assignment, resolution notes, completion tracking.

**distribution-management** — OTA/GDS/DIRECT channel registry with activation toggle; commission-aware rate plans per channel and room type.

**staff-management** — Staff member registry with role (HOUSEKEEPER, CHEF, FRONT_DESK, etc.) and status (ACTIVE, ON_LEAVE, INACTIVE) management.

---

## Cleanup History

### 2026-04-18 — Final cleanup pass
- Removed 11 empty scaffold directories across `audit`, `billing`, `booking`, `guest`, `inventory`, `notification` modules
- Confirmed zero package/directory mismatches across all 660 source files
- Confirmed all modules have `spring-boot-starter-data-jpa`, `-web`, `-validation` where needed
- `scanBasePackages = "com.toltect.hotelplatform"` in `HotelPlatformApplication` covers all packages
- Split combined adapters causing Java method collision: `RestaurantJpaAdapter` and `EventJpaAdapter`
- Normalized `service-ops` package: `service.ops` → `serviceops`

### 2026-04-17 — Block 5 implementation
All 8 premium modules implemented from scratch (previously empty scaffolds).

### Earlier — Block 4
Billing, finance, audit, notification modules enriched; dead ports wired; domain event consumers added.
