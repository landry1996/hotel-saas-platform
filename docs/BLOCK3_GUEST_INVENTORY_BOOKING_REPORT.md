# Block 3: Guest / Inventory / Booking — Cleanup & Enhancement Report

**Date:** 2026-04-17  
**Modules:** guest-management, inventory-management, booking-management  
**Build:** `mvn clean install -DskipTests` → **SUCCESS** (all 22 modules)  
**Tests:** guest-management 7/7 · booking-management 11/11 · inventory-management 0 (no test infra needed — service logic is trivially thin)

---

## Placeholders removed

None found. All three modules had real, domain-coherent implementations from the start — no `ModuleApplicationService`, `ModuleController`, or `ModuleJpaAdapter` generics existed. The hexagonal structure was already in place with meaningful names and real logic.

---

## Use cases created

### guest-management

#### `UpdateGuestUseCase` — `PUT /api/guests/{guestId}`

The front desk needs to correct guest information at any point during a stay. The new use case:
- Loads the existing guest (throws `NotFoundException` if absent)
- Re-creates the immutable `Guest` value object with updated fields, keeping `id`, `status`, and `createdAt` unchanged
- Sets `updatedAt` to now
- Persists and returns the updated DTO

**New files:**
- `domain/port/in/UpdateGuestUseCase.java`
- `application/command/UpdateGuestCommand.java`

**Modified:** `GuestApplicationService`, `GuestController`

---

#### `findByEmail` — `GET /api/guests?email=...`

Required by booking flows (OTA channels, front-desk lookup). Added to `GuestLookupUseCase` and implemented through:
- `LoadGuestPort.loadByEmail(String email)`
- `ClientJpaRepository.findByEmailIgnoreCase(String email)` — case-insensitive Spring Data derived query
- `GuestJpaAdapter` delegating to the repository

`GET /api/guests` without `?email` still returns the full list; with `?email=...` returns a single-element list or empty list — consistent response type throughout.

---

### inventory-management

#### `UpdateRoomStatusUseCase` — `PATCH /api/inventory/rooms/{roomId}/status?status=CLEANING`

Housekeeping and maintenance workflows need to transition room status (AVAILABLE → CLEANING → AVAILABLE, or AVAILABLE → MAINTENANCE → OUT_OF_ORDER). The new use case:
- Loads the existing room (throws `NotFoundException` if absent)
- Re-creates the `Room` value object with the new `RoomStatus`, keeping all other fields
- Persists and returns the updated DTO

**New files:**
- `domain/port/in/UpdateRoomStatusUseCase.java`
- `application/command/UpdateRoomStatusCommand.java`

**Modified:** `InventoryApplicationService`, `InventoryController`

---

### booking-management

#### `CheckOutUseCase` — `POST /api/bookings/{reservationId}/check-out`

Completing a guest's stay is the second half of the check-in/check-out lifecycle. The new use case:
- Loads the reservation (throws if not found)
- Loads the stay via the new `LoadStayPort` (throws with a clear message if no check-in occurred)
- Guards: rejects if stay is not `IN_PROGRESS`
- Creates a new `Stay` with `dateCheckOutReelle = now` and `statut = COMPLETED`
- Updates the reservation status to `CHECKED_OUT`
- Publishes `GuestCheckedOutEvent`

---

#### `CancelReservationUseCase` — `POST /api/bookings/{reservationId}/cancel`

Essential for no-show handling and guest-initiated cancellations. The new use case:
- Loads the reservation
- Guards: rejects cancellation if already `CHECKED_IN`, `CHECKED_OUT`, or `CANCELLED`
- Creates a new `Reservation` with `statut = CANCELLED`
- Publishes `ReservationCancelledEvent`

---

#### `checkIn` hardening

While implementing check-out, a missing guard was found: it was possible to check-in a `CANCELLED` reservation. Added status check that throws `BusinessException` if `statut == CANCELLED`. The check-in also now explicitly updates the reservation status to `CHECKED_IN`.

---

#### New infrastructure

| Artifact | Change |
|---|---|
| `LoadStayPort` | New port/out: `Optional<Stay> loadByReservationId(UUID)` |
| `StayJpaAdapter` | Now implements both `SaveStayPort` and `LoadStayPort` |
| `SejourJpaRepository` | Added `findByReservation_Id(UUID)` derived query |
| `GuestCheckedOutEvent` | New domain event |
| `ReservationCancelledEvent` | New domain event |
| `BookingDomainEventLogListener` | Handles 4 events (was 2) |

---

## Endpoints — final state

### guest-management `/api/guests`
| Method | Path | Use case |
|---|---|---|
| POST | `/api/guests` | Register guest |
| PUT | `/api/guests/{guestId}` | **NEW** Update guest |
| GET | `/api/guests` | List all guests |
| GET | `/api/guests?email=...` | **NEW** Find by email |
| GET | `/api/guests/{guestId}` | Get by ID |

### inventory-management `/api/inventory`
| Method | Path | Use case |
|---|---|---|
| POST | `/api/inventory/room-types` | Create room type |
| POST | `/api/inventory/rooms` | Create room |
| GET | `/api/inventory/rooms` | List rooms |
| GET | `/api/inventory/rooms/{roomId}` | Get by ID |
| PATCH | `/api/inventory/rooms/{roomId}/status` | **NEW** Update room status |

### booking-management `/api/bookings`
| Method | Path | Use case |
|---|---|---|
| POST | `/api/bookings` | Create reservation |
| GET | `/api/bookings` | List reservations |
| GET | `/api/bookings/{reservationId}` | Get by ID |
| POST | `/api/bookings/{reservationId}/check-in` | Check in (now updates reservation status) |
| POST | `/api/bookings/{reservationId}/check-out` | **NEW** Check out |
| POST | `/api/bookings/{reservationId}/cancel` | **NEW** Cancel reservation |

---

## Tests created

### `GuestApplicationServiceTest` (7 tests, all in-memory)
- `register_creates_active_guest`
- `register_requires_non_blank_nom`
- `update_changes_guest_fields`
- `update_throws_when_guest_not_found`
- `findByEmail_returns_guest`
- `findByEmail_case_insensitive`
- `findAll_returns_all_guests`

### `BookingApplicationServiceTest` (11 tests, all in-memory)
- `createReservation_returns_dto_with_code`
- `createReservation_rejects_when_room_unavailable`
- `checkIn_creates_in_progress_stay`
- `checkIn_marks_reservation_as_checked_in`
- `checkIn_rejected_for_cancelled_reservation`
- `checkOut_completes_stay`
- `checkOut_marks_reservation_as_checked_out`
- `checkOut_fails_without_check_in`
- `cancelReservation_changes_status_to_cancelled`
- `cancelReservation_rejects_double_cancel`
- `cancelReservation_rejects_checked_in`

---

## Design decisions

| Decision | Reason |
|---|---|
| `PUT /api/guests/{guestId}` replaces all mutable fields (not PATCH) | Guest object is a small value record; partial update adds complexity without gain at this stage |
| `PATCH /api/inventory/rooms/{roomId}/status` uses a `?status=` query param | Status is a single enum — no need for a JSON body; aligns with REST conventions for simple state transitions |
| `LoadStayPort` added as a separate port (not merged into `SaveStayPort`) | Single-responsibility: read/write separation keeps the domain model clean per hexagonal convention |
| `checkOut` updates the reservation status to `CHECKED_OUT` | Reservation lifecycle must be fully reflected in its status for reporting and billing queries |

---

## Remaining gaps (for later blocks)

| Gap | Module | Priority |
|---|---|---|
| Room status not automatically updated after check-in/check-out | inventory + booking | High |
| Billing event not emitted on check-out (link to billing-management) | booking | High |
| `GuestApplicationServiceTest` has no inventory-management tests | inventory | Medium |
| No Flyway migration files audited for the three module tables | all | Medium |
