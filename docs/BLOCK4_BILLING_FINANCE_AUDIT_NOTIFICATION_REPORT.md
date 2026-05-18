# Block 4: Billing / Finance / Audit / Notification — Cleanup & Enhancement Report

**Date:** 2026-04-17  
**Modules:** billing-management, finance-management, audit-management, notification-management  
**Build:** `mvn clean install -DskipTests` → **SUCCESS** (all 22 modules)  
**Tests:** billing-management 1/1 · notification-management 1/1 · finance-management 0 · audit-management 0

---

## Ports branchés

### billing-management

#### `AccountingLedgerQueryUseCase` — `GET /api/billing/journal`

The port/in interface existed but `BillingApplicationService` did not implement it and there was no controller endpoint. The adapter's `LoadAccountingJournalEntryPort` was also missing `loadAll()`.

**Changes:**
- Added `List<AccountingJournalEntry> loadAll()` to `LoadAccountingJournalEntryPort`
- Implemented `loadAll()` in `AccountingJournalJpaAdapter`
- Added `toDto(AccountingJournalEntry)` to `BillingMapper`
- `BillingApplicationService` now implements `AccountingLedgerQueryUseCase`; added `LoadAccountingJournalEntryPort` as constructor parameter
- `BillingController` wires `AccountingLedgerQueryUseCase` and exposes `GET /api/billing/journal`

#### `GuestCheckOutBillingListener` (new)

On check-in, a DRAFT invoice is created for the stay. On check-out, nothing happened. Added `GuestCheckOutBillingListener`:
- Listens to `GuestCheckedOutEvent`
- Loads the draft invoice by `stayId`
- If found and status is `DRAFT`, transitions it to `ISSUED`
- Publishes `InvoiceIssuedEvent` so downstream (audit, notification) are notified of the finalized bill

**New file:** `billing/application/service/GuestCheckOutBillingListener.java`

---

### finance-management

#### Closing step strategies — real period lifecycle management

All four `ClosingStepStrategy` implementations were stubs that only changed the close job status without touching the `AccountingPeriod` entity. Two of the four strategies have real business value in mutating the period:

| Strategy | Before | After |
|---|---|---|
| `ValidateNoPendingPostingStepStrategy` | Stub (no validation) | Unchanged — no "pending" concept exists in the posting model; status transition is the correct behaviour |
| `LockAccountingPeriodStepStrategy` | Stub (only updated job status) | Loads the `AccountingPeriod` and persists it with `LOCKED` status |
| `GenerateTrialBalanceStepStrategy` | Stub | Unchanged — trial balance is computed on-demand via `FinanceQueryUseCase`; no separate persistence needed |
| `MarkPeriodClosedStepStrategy` | Stub (only updated job status) | Loads the `AccountingPeriod` and persists it with `CLOSED` status; sets `completedAt` on the job |

**New enum value:** `AccountingPeriodStatus.LOCKED`

**Port extended:** `LoadAccountingPeriodPort.loadById(UUID)` — required by the two strategies above  
**Adapter updated:** `AccountingPeriodJpaAdapter` implements `loadById` via `repository.findById`

**`FinanceClosingConfiguration` updated:** injects `LoadAccountingPeriodPort` and `SaveAccountingPeriodPort` and passes them to the two real strategies.

---

## Événements Block 3 branchés (audit + notification)

`GuestCheckedOutEvent` and `ReservationCancelledEvent` were introduced in Block 3 but neither audit-management nor notification-management consumed them.

### audit-management

**New strategies:**
- `GuestCheckedOutAuditStrategy` — audit entry `GUEST_CHECKED_OUT` on `STAY`
- `ReservationCancelledAuditStrategy` — audit entry `RESERVATION_CANCELLED` on `RESERVATION`

**`CriticalActionAuditListener`** — added `onGuestCheckedOut` and `onReservationCancelled`  
**`DomainAuditMetricsListener`** — added `onGuestCheckedOut` and `onReservationCancelled` (Micrometer counters)

### notification-management

**New strategies:**
- `GuestCheckedOutNotificationStrategy` — internal notification to `stay:<stayId>`
- `ReservationCancelledNotificationStrategy` — internal notification to `guest:<guestId>`

**`DomainEventNotificationListener`** — added `onGuestCheckedOut` and `onReservationCancelled`

---

## Endpoints — final state

### billing-management `/api/billing`
| Method | Path | Use case |
|---|---|---|
| POST | `/api/billing/payments` | Register payment |
| POST | `/api/billing/invoices` | Issue invoice |
| POST | `/api/billing/refunds` | Refund payment |
| POST | `/api/billing/invoice-lines` | Add invoice line |
| POST | `/api/billing/exports/accounting` | Export accounting |
| GET | `/api/billing/reservations/{id}/payments` | List payments |
| GET | `/api/billing/payments/{id}/refunds` | List refunds |
| GET | `/api/billing/invoices` | List invoices |
| GET | `/api/billing/invoices/{id}` | Get invoice |
| GET | `/api/billing/invoices/{id}/lines` | List invoice lines |
| GET | `/api/billing/journal` | **NEW** List journal entries |

### finance-management `/api/finance`
| Method | Path | Use case |
|---|---|---|
| POST | `/api/finance/ledger-accounts` | Create ledger account |
| GET | `/api/finance/ledger-accounts` | List accounts |
| POST | `/api/finance/periods` | Open accounting period |
| GET | `/api/finance/periods` | List periods |
| GET | `/api/finance/trial-balance` | Generate trial balance |
| POST | `/api/finance/approvals` | Create approval request |
| POST | `/api/finance/approvals/approve` | Approve |
| POST | `/api/finance/approvals/reject` | Reject |
| GET | `/api/finance/approvals` | List approvals |
| POST | `/api/finance/period-closing/start` | Start closing |
| POST | `/api/finance/period-closing/execute` | Execute closing |

### audit-management `/api/audit`
| Method | Path | Use case |
|---|---|---|
| GET | `/api/audit/logs` | List audit logs |

### notification-management `/api/notifications`
| Method | Path | Use case |
|---|---|---|
| GET | `/api/notifications` | List notifications |

---

## Décisions importantes

| Décision | Raison |
|---|---|
| `AccountingLedgerQueryUseCase` implemented in `BillingApplicationService`, not a new class | The service already owns all billing ports; adding a 9th interface is cheaper than a new service with partial port duplication |
| `LOCKED` added to `AccountingPeriodStatus` | Accounting standard: a period must be locked before it can be closed, preventing new postings during the balance verification phase |
| `GuestCheckOutBillingListener` only finalizes DRAFT invoices | Check-out can theoretically be called twice (bug fix flow); guard prevents double-ISSUED |
| `ValidateNoPendingPostingStepStrategy` and `GenerateTrialBalanceStepStrategy` left as status-only transitions | No pending-posting concept in the journal model; trial balance is computed on-demand. Introducing fake validation would violate the block instruction |
| Billing test updated to add `LoadAccountingJournalEntryPort` mock | Constructor arity changed; test was the only call site |

---

## Remaining gaps (for later blocks)

| Gap | Module | Priority |
|---|---|---|
| Room status not automatically set to AVAILABLE after check-out | inventory + booking integration | High |
| `FinanceApplicationService.generateTrialBalance` aggregates by `journalCode`, not by `GeneralLedgerAccount` code | finance | Medium |
| Audit log has no date-range or entity-type filter — `GET /api/audit/logs` returns everything | audit | Medium |
| Notification channels (EMAIL, SMS) are all demo/logging — no real dispatch wired by default | notification | Low |
| Period closing `execute()` does not guard against re-execution of an already-CLOSED job | finance | Medium |
