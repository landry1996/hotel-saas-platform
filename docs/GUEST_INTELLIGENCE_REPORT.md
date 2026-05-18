# Guest Intelligence & Segmentation — Module Report

## Overview

`guest-intelligence` adds a **real-time guest intelligence layer** to the platform.  
It is **purely additive** — no existing module is modified.

The module delivers:
- **Guest 360° Profile**: live aggregation of booking, loyalty, billing and segment data
- **RFM Segmentation**: Recency / Frequency / Monetary scoring with 6-tier classification
- **Next-Stay Prediction**: heuristic placeholder wired for ML upgrade
- **Sentiment Analysis**: placeholder wired for NLP engine integration
- **Personalised Recommendations**: rule-based engine, 10 recommendation types
- **Marketing Hooks**: notification outbox integration + domain event on segment upgrade

**Package root:** `com.toltect.hotelplatform.intelligence`

---

## Architecture

```
infrastructure/listener    ← GuestCheckedInEvent / ReservationCancelledEvent → segment refresh
infrastructure/scheduler   ← nightly cron (02:00) → bulk segment refresh
infrastructure/web         ← REST API /api/intelligence/**
infrastructure/persistence ← JPA entities + Spring Data repos + adapters
application/service        ← GuestProfileApplicationService, GuestSegmentApplicationService
domain/service             ← GuestSegmentationEngine, RecommendationEngine (pure logic)
domain/model               ← GuestSegment, GuestRecommendation (persisted)
                              NextStayPrediction, SentimentScore (value objects)
domain/port/in|out         ← hexagonal boundaries
```

---

## RFM Segmentation

### Scoring

| Dimension | Input | 0 | 1 | 2 | 3 | 4 | 5 |
|-----------|-------|---|---|---|---|---|---|
| **Recency** | Days since last checkout | No stays | > 365d | ≤ 365d | ≤ 180d | ≤ 90d | ≤ 30d |
| **Frequency** | Completed stays | 0 | 1 | 2–3 | 4–6 | 7–10 | > 10 |
| **Monetary** | Total spend (EUR) | 0 | < 500 | 500–1 499 | 1 500–4 999 | 5 000–14 999 | ≥ 15 000 |

### Segment Classification (RFM total 0–15)

| Segment | Condition | Description |
|---------|-----------|-------------|
| `NEW` | f = 0, or f = 1 with r > 1 | No completed stays or single recent first visit |
| `CHURNED` | rfm 1–6 and r ≤ 1 | Long inactive — hasn't visited in > 1 year |
| `AT_RISK` | rfm 1–6, r > 1, f > 1 | Was active, engagement declining |
| `REGULAR` | rfm 7–9 | Steady mid-value guest |
| `VIP_PROSPECT` | rfm 10–12 | High engagement, approaching premium |
| `PREMIUM` | rfm 13–15 | Top-tier: high recency + frequency + spend |

Segments are **persisted** in `guest_segment` and refreshed:
1. After every check-in / cancellation (event-driven, `@Async`)
2. Nightly at 02:00 via `SegmentationRefreshScheduler`
3. On demand via `POST /api/intelligence/guests/{guestId}/segment`

---

## Guest 360° Profile

Assembled **on demand** (not persisted) by `GuestProfileApplicationService`:

```
Guest base data      → GuestLookupUseCase (guest-management)
Loyalty snapshot     → LoyaltyQueryUseCase (loyalty-management)
Booking history      → BookingQueryUseCase (booking-management) → filter CHECKED_OUT
Segment              → GuestSegmentApplicationService (this module, cached or fresh)
Next-stay prediction → NextStayPredictionService (heuristic)
Sentiment            → SentimentAnalysisService (placeholder)
Active recs          → LoadGuestRecommendationPort (this module)
```

**Response shape — `GuestProfile360Dto`:**

| Field | Source |
|-------|--------|
| `fullName`, `email`, `guestStatus`, `preferenceLangue` | guest-management |
| `memberNumber`, `loyaltyTier`, `pointsBalance` | loyalty-management |
| `totalCompletedStays`, `totalSpent`, `lastStayDate` | booking-management |
| `currentSegment` | this module (RFM) |
| `nextStayPrediction` | heuristic / ML placeholder |
| `sentiment` | NLP placeholder |
| `activeRecommendations` | this module (sorted by priority desc) |

---

## Recommendation Engine

Rule-based. 10 recommendation types:

| Type | Segment Trigger | Valid Days |
|------|-----------------|-----------|
| `LOYALTY_ENROLL` | NEW + no loyalty account | 30 |
| `UPSELL_SPA` | NEW, REGULAR | 14 / 30 |
| `COMEBACK_OFFER` | CHURNED | 60 |
| `EARLY_BOOKING_DISCOUNT` | AT_RISK | 45 |
| `UPSELL_DINING` | AT_RISK, PREMIUM | 30 |
| `LOYALTY_TIER_UPGRADE` | REGULAR (close to next tier), VIP_PROSPECT | 30 |
| `UPSELL_LATE_CHECKOUT` | VIP_PROSPECT | 30 |
| `EXCLUSIVE_BENEFIT` | PREMIUM + PLATINUM loyalty | 30 |
| `BIRTHDAY_OFFER` / `ANNIVERSARY_OFFER` | — (hook, not yet triggered) | — |

Recommendations are persisted with statuses: `PENDING → SENT → ACCEPTED / DISMISSED / EXPIRED`.

---

## Next-Stay Prediction (Placeholder)

**Algorithm:** average inter-stay interval from all completed `dateDepartPrevue` dates.  
**Confidence:** `min(0.9, 0.3 + stays × 0.06)`.  
**Upgrade path:** replace `NextStayPredictionService.predict()` with a REST call to a SageMaker / Vertex AI / ONNX endpoint.

---

## Sentiment Analysis (Placeholder)

Currently returns `NEUTRAL (0.5)` for all guests.  
**Integration points already identified:**
- `DigitalCheckOut.feedbackNote` from `guest-journey-management`
- In-room message content from `GuestMessage`
- External review platforms (TripAdvisor, Google Reviews)

**Upgrade path:** replace `SentimentAnalysisService.analyze()` with an NLP call.

---

## Domain Events

| Event | Published By | When |
|-------|-------------|------|
| `GuestSegmentUpdatedEvent` | `GuestSegmentApplicationService` | When segment changes between computations |

`GuestIntelligenceEventListener` listens to:
- `GuestSegmentUpdatedEvent` → sends upgrade notification via outbox (EMAIL)
- `GuestCheckedInEvent` → re-segments + regenerates recommendations
- `ReservationCancelledEvent` → re-segments (may trigger AT_RISK promotion)

---

## REST API — `/api/intelligence`

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/guests/{id}/profile` | Build full 360° profile |
| `GET` | `/guests/{id}/segment` | Get or compute segment |
| `POST` | `/guests/{id}/segment` | Force segment recomputation |
| `POST` | `/guests/{id}/recommendations` | Generate recommendations |
| `GET` | `/segments` | List all guest segments |
| `GET` | `/segments/{type}` | Filter by NEW, REGULAR, PREMIUM… |
| `POST` | `/bulk/segment-all` | Trigger full tenant re-segmentation |

---

## Database Migration

**`V13__tenant_guest_intelligence.sql`** — applied per `htl_<tenant_code>` schema:

```sql
guest_segment       -- id, guest_id UNIQUE, segment, rfm/r/f/m scores, computed_at, valid_until
guest_recommendation -- id, guest_id, recommendation_type, title, body, priority, status, expires_at
```

Indexes: `guest_id`, `segment`, `(guest_id, status)`.

---

## Module Dependencies

```
shared-kernel, technical-foundation
guest-management    ← GuestLookupUseCase, GuestDto
booking-management  ← BookingQueryUseCase, ReservationDto, GuestCheckedInEvent, ReservationCancelledEvent
billing-management  ← (available for future invoice-based monetary enrichment)
loyalty-management  ← LoyaltyQueryUseCase, LoyaltyAccountDto
notification-management ← SaveNotificationOutboxPort (upgrade alerts)
```

---

## Design Decisions

**Why filter `listReservations()` in-memory?**  
`BookingQueryUseCase` does not expose a `findByGuestId` query. In this modular monolith, all tenant data is already scoped to the current schema, so the full list is bounded. Add a dedicated port method when volume justifies it.

**Why persist segments but not the 360 profile?**  
Segments are stable for up to 24h (slow-changing) and queried frequently (bulk marketing). The 360 profile is highly dynamic (live loyalty balance, active bookings) — caching it would require invalidation logic with no gain.

**Why rule-based recommendations first?**  
Rules are auditable, explainable, and deployable without ML infrastructure. The `RecommendationEngine` is a plain `@Component` with a single `generate()` method — swapping it for an ML scoring service requires only a single class change with no API or DB impact.

**Why heuristic next-stay prediction?**  
The inter-stay interval heuristic delivers useful output from day 1 with zero external dependencies, while the `NextStayPredictionService` interface cleanly isolates the replacement point for a real model.
