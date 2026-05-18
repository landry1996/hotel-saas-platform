# Workflow / Saga Orchestration — Module Report

## Overview

`workflow-management` adds a **durable saga orchestration layer** to the platform.
It is purely additive — existing domain event listeners are untouched.
The module introduces a lightweight process-manager engine built on Spring Boot and JPA,
with no external dependencies (no Axon, no Temporal, no message broker).

**Package root:** `com.toltect.hotelplatform.workflow`

---

## Architecture

### Layered design

```
infrastructure/listener  ← domain events → saga trigger (additive bridge)
infrastructure/web       ← REST API (manual trigger, retry, query)
application/service      ← saga services, SagaRunner, SagaStepExecutor, mapper
domain/saga/*            ← saga orchestrators + step implementations (@Component)
domain/model             ← SagaInstance, SagaStepRecord (immutable records)
domain/port/in|out       ← hexagonal boundaries
infrastructure/persistence ← JPA entities, adapters, Spring Data repos
```

### Saga engine

| Component | Role |
|-----------|------|
| `SagaStep` | Interface: `name()`, `execute(context)`, `compensate(context)` |
| `SagaStepExecutor` | Wraps each step in `@Transactional(REQUIRES_NEW)` — Spring proxy separates transactions |
| `SagaRunner` | Drives the step loop; on failure triggers reverse compensation; NOT `@Transactional` itself so each save is committed independently |
| `SagaInstance` | Immutable record with builder-style `with*()` methods for state transitions |

### Context blackboard

Steps communicate via a `Map<String, String>` — the saga blackboard.
All values are strings; steps parse what they need. The map is serialized to JSON
and stored in `saga_instance.context_json` between steps for durability.

---

## Sagas

### CheckInSaga

**Trigger:** `GuestCheckedInEvent` (async via `SagaTriggerListener`) or `POST /api/sagas/check-in`

**Correlation ID:** `reservationId`

| Step | Module | Action | Compensation |
|------|--------|--------|--------------|
| `ISSUE_INVOICE` | billing | `IssueInvoiceUseCase.issue()` | No-op (dedicated refund flow) |
| `EARN_CHECK_IN_POINTS` | loyalty | `EarnPointsUseCase.earn(+100 pts)` | No-op (debit on cancellation) |
| `SEND_CHECKIN_NOTIFICATION` | notification | Push to outbox | No-op |
| `AUDIT_CHECK_IN` | audit | `SaveAuditLogPort.save()` | Audit reversal log |

---

### BookingCancellationSaga

**Trigger:** `ReservationCancelledEvent` (async via `SagaTriggerListener`) or `POST /api/sagas/booking-cancellation`

**Correlation ID:** `reservationId`

| Step | Module | Action | Compensation |
|------|--------|--------|--------------|
| `CANCEL_BOOKING` | booking | `CancelReservationUseCase.cancelReservation()` | No-op (manual) |
| `REFUND_PAYMENT` | billing | Query latest payment → `RefundPaymentUseCase.refund()` | No-op (irreversible) |
| `REVOKE_POINTS` | loyalty | `EarnPointsUseCase.earn(-N pts)` — semantic debit | No-op |
| `SEND_CANCELLATION_NOTIFICATION` | notification | Push to outbox with refund amount | No-op |
| `AUDIT_CANCELLATION` | audit | `SaveAuditLogPort.save()` | No-op |

---

### PeriodClosingSaga

**Trigger:** Manual only via `POST /api/sagas/period-closing`

**Correlation ID:** `periodId`

| Step | Module | Action | Compensation |
|------|--------|--------|--------------|
| `VALIDATE_INVOICES` | billing | List invoices, flag unpaid as warnings | No-op |
| `START_PERIOD_CLOSING` | finance | `AccountingPeriodClosingUseCase.start()` → writes `closingJobId` to context | No-op |
| `EXECUTE_PERIOD_CLOSING` | finance | `AccountingPeriodClosingUseCase.execute()` | No-op |
| `GENERATE_TRIAL_BALANCE` | finance | `FinanceQueryUseCase.generateTrialBalance()` → totals to context | No-op |
| `SEND_PERIOD_CLOSING_NOTIFICATION` | notification | Push to outbox with debit/credit totals | No-op |
| `AUDIT_PERIOD_CLOSING` | audit | `SaveAuditLogPort.save()` | No-op |

---

## Saga State Machine

```
STARTED → IN_PROGRESS → COMPLETED
                      ↘ FAILED → COMPENSATING → COMPENSATED
```

Each state transition is persisted **immediately** in its own committed transaction.
If the process crashes mid-saga, the state in `saga_instance` tells exactly which step
to resume from.

---

## Ports / Use Cases

| Interface | Description |
|-----------|-------------|
| `StartCheckInSagaUseCase` | Trigger CheckInSaga |
| `StartBookingCancellationSagaUseCase` | Trigger BookingCancellationSaga |
| `StartPeriodClosingSagaUseCase` | Trigger PeriodClosingSaga |
| `SagaQueryUseCase` | Find by id / correlationId / type / state |
| `RetrySagaUseCase` | Resume a FAILED saga from its last failed step |

---

## REST API — `/api/sagas`

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/check-in` | Manually start CheckInSaga |
| `POST` | `/booking-cancellation` | Manually start BookingCancellationSaga |
| `POST` | `/period-closing` | Start PeriodClosingSaga (finance-team only) |
| `POST` | `/{sagaId}/retry` | Resume a FAILED saga |
| `GET` | `/` | List all sagas |
| `GET` | `/{sagaId}` | Get saga by ID |
| `GET` | `/correlation/{correlationId}` | All sagas for a business entity |
| `GET` | `/by-type/{type}` | Filter by CHECK_IN, BOOKING_CANCELLATION, PERIOD_CLOSING |
| `GET` | `/by-state/{state}` | Filter by STARTED, IN_PROGRESS, COMPLETED, FAILED, … |

---

## Event Integration

### SagaTriggerListener (additive — never replaces existing listeners)

| Domain Event | Saga Started |
|--------------|-------------|
| `GuestCheckedInEvent` | CheckInSaga |
| `ReservationCancelledEvent` | BookingCancellationSaga |

Both listeners are `@Async` — they run after the originating transaction commits,
so the saga never blocks or rolls back the booking domain.

### Saga Domain Events Published

| Event | When |
|-------|------|
| `SagaStartedEvent` | Saga transitions to IN_PROGRESS |
| `SagaStepExecutedEvent` | After each step (COMPLETED or FAILED) |
| `SagaFailedEvent` | Saga hits a step exception |
| `SagaCompletedEvent` | All steps succeed |

---

## Database Migration

**`V12__tenant_workflow_saga.sql`** — runs in each `htl_<tenant_code>` schema:

```sql
saga_instance   -- id, correlation_id, type, state, current_step_index, context_json
saga_step_log   -- saga_instance_id (FK), step_index, step_name, status, executed_at, error_message
```

Indexes: `correlation_id`, `type`, `state`, `(type, state)` composite.

---

## Module Dependencies

```
shared-kernel, technical-foundation
booking-management      ← CancelReservationUseCase, BookingQueryUseCase, GuestCheckedInEvent, ReservationCancelledEvent
billing-management      ← IssueInvoiceUseCase, RefundPaymentUseCase, BillingQueryUseCase
loyalty-management      ← EarnPointsUseCase
notification-management ← SaveNotificationOutboxPort
finance-management      ← AccountingPeriodClosingUseCase, FinanceQueryUseCase
audit-management        ← SaveAuditLogPort
```

---

## Design Decisions

**Why not Axon/Temporal?**
The platform is a modular monolith with shared JPA transactions available.
A lightweight custom engine avoids external runtime dependencies while providing
the same durable-state guarantees for the current scale.

**Why `REQUIRES_NEW` per step?**
Each step commits its work independently. If the JVM crashes after step 2,
steps 0-1 are persisted and committed. On restart, `RetrySagaUseCase.retry(sagaId)`
resumes from step 2 using `SagaInstance.currentStepIndex`.

**Why a blackboard (`Map<String, String>`)?**
Steps need to pass output to later steps (e.g., `invoiceId` from IssueInvoice →
available to all subsequent steps). The map is serialized to `context_json` for durability.
Using strings avoids Jackson type-erasure issues with generic types.

**Coexistence with existing listeners**
`SagaTriggerListener` and the existing module-level listeners (e.g., `BookingEventListener`
in guest-journey-management) both listen to the same Spring application events.
Spring dispatches to both — no conflict, no ordering dependency.
