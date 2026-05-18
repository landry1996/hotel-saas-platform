# Guest Journey Management — Module Report

## Overview

The `guest-journey-management` module delivers the full digital guest lifecycle:
mobile check-in, mobile check-out, in-room messaging, room service digital handoff
to the restaurant, and proactive upsell suggestions triggered automatically on arrival.

**Package root:** `com.toltect.hotelplatform.journey`

---

## Module Dependencies

```
shared-kernel
technical-foundation
guest-management
booking-management
```

The module does **not** depend on `restaurant-management`.
Room-service handoff uses `RoomServiceOrderPlacedEvent` — the restaurant module
may listen to this event by adding a dependency on `guest-journey-management`.

---

## Domain Model

### Aggregates / Value Objects

| Class | Type | Description |
|-------|------|-------------|
| `DigitalCheckIn` | Record | Mobile check-in request lifecycle |
| `DigitalCheckOut` | Record | Mobile check-out request lifecycle |
| `GuestMessage` | Record | Single in-room message (threaded by `stayId`) |
| `RoomServiceOrder` | Record | Room service order with item list |
| `RoomServiceItem` | Record (value object) | Individual line item on an order |
| `UpsellSuggestion` | Record | Proactive upsell offer sent to guest |

### Enums

| Enum | Values |
|------|--------|
| `DigitalCheckInStatus` | `PENDING`, `CONFIRMED`, `CANCELLED` |
| `DigitalCheckOutStatus` | `REQUESTED`, `CONFIRMED`, `COMPLETED` |
| `MessageDirection` | `GUEST_TO_HOTEL`, `HOTEL_TO_GUEST` |
| `MessageStatus` | `SENT`, `DELIVERED`, `READ` |
| `RoomServiceOrderStatus` | `PENDING`, `CONFIRMED`, `IN_PREPARATION`, `OUT_FOR_DELIVERY`, `DELIVERED`, `CANCELLED` |
| `UpsellType` | `ROOM_UPGRADE`, `DINING_PACKAGE`, `SPA_TREATMENT`, `LATE_CHECKOUT`, `EARLY_CHECKIN`, `EXCURSION`, `MINIBAR_PACKAGE` |
| `UpsellStatus` | `SENT`, `ACCEPTED`, `DECLINED`, `EXPIRED` |

### Domain Events

| Event | Published when |
|-------|---------------|
| `DigitalCheckInConfirmedEvent` | Staff confirms a guest's mobile check-in |
| `DigitalCheckOutConfirmedEvent` | Staff confirms a guest's mobile check-out |
| `RoomServiceOrderPlacedEvent` | Guest places a room service order (restaurant listens) |
| `UpsellAcceptedEvent` | Guest accepts an upsell suggestion |

---

## Ports / Use Cases

### Ports/In (use cases)

| Interface | Methods |
|-----------|---------|
| `MobileCheckInUseCase` | `submitCheckIn`, `confirmCheckIn`, `cancelCheckIn` |
| `MobileCheckOutUseCase` | `requestCheckOut`, `confirmCheckOut` |
| `InRoomMessagingUseCase` | `sendMessage`, `replyMessage`, `markRead`, `getThread` |
| `RoomServiceUseCase` | `placeOrder`, `confirmOrder`, `markDelivered`, `cancelOrder` |
| `UpsellUseCase` | `suggestUpsell`, `acceptSuggestion`, `declineSuggestion` |
| `GuestJourneyQueryUseCase` | `getCheckIn`, `getCheckOut`, `getMessageThread`, `getOrders`, `getSuggestions` |

### Ports/Out (persistence contracts)

`Save*Port` + `Load*Port` for each of the 5 aggregates.

---

## Application Services

| Service | Key Logic |
|---------|-----------|
| `MobileCheckInService` | On `confirmCheckIn`: calls `CheckInUseCase.checkIn(reservationId)` (booking module) + publishes `DigitalCheckInConfirmedEvent` |
| `MobileCheckOutService` | On `confirmCheckOut`: calls `CheckOutUseCase.checkOut(reservationId)` + publishes `DigitalCheckOutConfirmedEvent` |
| `InRoomMessagingService` | Stores messages with `SENT` status; `markRead` flips to `READ` |
| `RoomServiceService` | On `placeOrder`: publishes `RoomServiceOrderPlacedEvent` for restaurant handoff |
| `UpsellService` | On `acceptSuggestion`: publishes `UpsellAcceptedEvent` |
| `GuestJourneyQueryService` | Read-only (`@Transactional(readOnly=true)`) query facade |

---

## Proactive Automation — BookingEventListener

```
GuestCheckedInEvent (from booking-management)
  → load reservation to resolve guestId
  → send welcome HOTEL_TO_GUEST message via InRoomMessagingUseCase
  → create 3 upsell suggestions (SPA_TREATMENT, DINING_PACKAGE, LATE_CHECKOUT)
     with 24-hour expiry
```

The listener is `@Async` — it does not block the booking transaction.

---

## Infrastructure

### JPA Entities

| Entity | Table |
|--------|-------|
| `DigitalCheckInJpaEntity` | `digital_check_in` |
| `DigitalCheckOutJpaEntity` | `digital_check_out` |
| `GuestMessageJpaEntity` | `guest_message` |
| `RoomServiceOrderJpaEntity` | `room_service_order` |
| `RoomServiceItemEmbeddable` (@Embeddable) | `room_service_order_item` |
| `UpsellSuggestionJpaEntity` | `upsell_suggestion` |

### Adapters

Each adapter implements both `Save*Port` and `Load*Port` for its aggregate:
`DigitalCheckInJpaAdapter`, `DigitalCheckOutJpaAdapter`, `GuestMessageJpaAdapter`,
`RoomServiceOrderJpaAdapter`, `UpsellSuggestionJpaAdapter`.

---

## REST API

### GuestJourneyController — `/api/guest-journey`

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/check-in` | Submit mobile check-in |
| `POST` | `/check-in/{id}/confirm` | Confirm check-in (triggers booking check-in) |
| `POST` | `/check-in/{id}/cancel` | Cancel check-in |
| `GET` | `/check-in/reservation/{reservationId}` | Get check-in for a reservation |
| `POST` | `/check-out` | Request mobile check-out |
| `POST` | `/check-out/{id}/confirm` | Confirm check-out (triggers booking check-out) |
| `GET` | `/check-out/reservation/{reservationId}` | Get check-out for a reservation |
| `POST` | `/room-service/orders` | Place room service order |
| `POST` | `/room-service/orders/{id}/confirm` | Confirm order |
| `POST` | `/room-service/orders/{id}/deliver` | Mark delivered |
| `POST` | `/room-service/orders/{id}/cancel` | Cancel order |
| `GET` | `/room-service/reservation/{reservationId}` | List orders for a reservation |
| `POST` | `/upsell` | Create upsell suggestion (staff/admin) |
| `POST` | `/upsell/{id}/accept` | Guest accepts suggestion |
| `POST` | `/upsell/{id}/decline` | Guest declines suggestion |
| `GET` | `/upsell/guest/{guestId}` | List suggestions for a guest |

### InRoomController — `/api/in-room`

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/messages` | Send new message |
| `POST` | `/messages/reply` | Reply to an existing message |
| `POST` | `/messages/{id}/read` | Mark message as read |
| `GET` | `/messages/stay/{stayId}` | Get full thread for a stay |

---

## Database Migration

**`V11__tenant_guest_journey.sql`** — runs in each `htl_<tenant_code>` schema:

- `digital_check_in` + indexes on `reservation_id`, `guest_id`
- `digital_check_out` + index on `reservation_id`
- `guest_message` + indexes on `stay_id`, `guest_id`
- `room_service_order` + indexes on `reservation_id`, `guest_id`
- `room_service_order_item` (child table, FK → `room_service_order`)
- `upsell_suggestion` + indexes on `guest_id`, `reservation_id`, `status`

---

## Integration Points

| Integration | Mechanism |
|-------------|-----------|
| Booking check-in sync | `MobileCheckInService` calls `CheckInUseCase.checkIn()` |
| Booking check-out sync | `MobileCheckOutService` calls `CheckOutUseCase.checkOut()` |
| Restaurant handoff | `RoomServiceOrderPlacedEvent` published; restaurant listens |
| Arrival automation | `GuestCheckedInEvent` consumed → welcome message + upsell suggestions |
| Upsell acceptance | `UpsellAcceptedEvent` published for downstream (billing, loyalty) |
