# Platform Admin Security — Sécurité & Audit

## Overview

The `/platform-admin/security` page provides a real-time security and audit dashboard for platform administrators. It replaces the previous "EN DÉVELOPPEMENT" stub with a fully functional interface.

## Backend Endpoints

All endpoints are under `/api/platform/admin/security` and require role `PLATFORM_SUPER_ADMIN` or `PLATFORM_SECURITY_AUDITOR`.

### `GET /api/platform/admin/security/overview`

Returns aggregated KPIs computed at call time.

**Response: `SecurityOverviewDto`**
```json
{
  "auditEventsToday": 142,
  "deniedEventsToday": 7,
  "activeSupportAccesses": 2,
  "pendingSupportRequests": 1,
  "suspendedTenants": 0,
  "computedAt": "2025-04-30T10:00:00Z"
}
```

| Field | Source |
|---|---|
| `auditEventsToday` | Count of `platform_audit_log` rows since midnight UTC |
| `deniedEventsToday` | Count of rows with `eventType` containing DENIED/REJECTED/UNAUTHORIZED/REVOKED |
| `activeSupportAccesses` | `support_access_request` rows with status=APPROVED and not expired |
| `pendingSupportRequests` | Rows with status=REQUESTED |
| `suspendedTenants` | `tenant` rows with status=SUSPENDED |

### `GET /api/platform/admin/security/audit-events`

Returns up to 200 most recent platform audit events ordered by `occurredAt DESC`.

**Response: `List<PlatformAuditEventDto>`**
```json
[
  {
    "id": "uuid",
    "eventType": "TENANT_SUSPENDED",
    "actorEmail": "admin@platform.com",
    "actorUserId": "uuid",
    "targetTenantId": "uuid",
    "ipAddress": "192.168.1.1",
    "occurredAt": "2025-04-30T09:45:00Z"
  }
]
```

**Filters (via existing endpoints):**
- By tenant: `GET /api/platform/admin/security/audit-log/by-tenant/{tenantId}`
- By event type: `GET /api/platform/admin/security/audit-log/by-event?eventType=DENIED`
- By date range: `GET /api/platform/admin/security/audit-log/range?from=...&to=...`

### `GET /api/platform/admin/security/suspicious-activity`

Returns suspicious events from the last 7 days with severity classification.

**Severity rules (applied to `eventType`):**
| Keyword | Severity |
|---|---|
| UNAUTHORIZED | CRITICAL |
| DENIED | HIGH |
| REJECTED | MEDIUM |
| REVOKED | LOW |

**Response: `List<SuspiciousActivityDto>`**
```json
[
  {
    "id": "uuid",
    "eventType": "ACCESS_DENIED",
    "description": "Suspicious event detected: ACCESS_DENIED",
    "actorEmail": "user@hotel.com",
    "targetTenantId": "uuid",
    "ipAddress": "10.0.0.1",
    "detectedAt": "2025-04-29T14:22:00Z",
    "severity": "HIGH"
  }
]
```

### `GET /api/platform/admin/security/compliance-export?format=csv|json`

Downloads an audit log export as a file attachment.

- `format=json` (default) → `compliance_export_YYYYMMDD_HHmmss.json`
- `format=csv` → `compliance_export_YYYYMMDD_HHmmss.csv`

CSV columns: `id, eventType, actorEmail, actorUserId, targetTenantId, ipAddress, userAgent, occurredAt`

## Access Control

| Role | Access |
|---|---|
| `PLATFORM_SUPER_ADMIN` | Full access to all endpoints |
| `PLATFORM_SECURITY_AUDITOR` | Full read access + export |
| `PLATFORM_SUPPORT` | No access to security endpoints |
| `PLATFORM_BILLING_ADMIN` | No access to security endpoints |

Guest personal data (name, address, payment data) is never included in audit exports. The audit log records actor emails (platform staff) and tenant IDs only.

## Frontend Service

`src/app/core/services/platform-security.service.ts`

```typescript
getOverview(): Observable<SecurityOverview>
getAuditEvents(filters?: AuditEventFilters): Observable<AuditEvent[]>
getSuspiciousActivity(): Observable<SuspiciousActivity[]>
exportCompliance(format: 'csv' | 'json'): Observable<Blob>
```

The service routes filter calls to the appropriate backend endpoint (range query, tenant filter, event type filter, or full list).

## Component

`src/app/features/platform-admin/security/security-audit.component.ts`

### Tabs

1. **Journal d'audit** — Paginated audit event table with tenant/event-type filters
2. **Activités suspectes** — Severity-classified cards for the last 7 days
3. **Accès Support** — Active/pending/expired/revoked support access requests with revoke button

### KPI Cards

Loaded on component init from `/overview`. Shows skeleton placeholders while loading.

### Compliance Export

"Export CSV" and "Export JSON" buttons trigger a file download via `Blob` URL. Uses `URL.createObjectURL()` and a hidden `<a>` element.

## Audit Data Flow

```
HTTP Request
    → Spring Security (@PreAuthorize)
    → PlatformSecurityAdminController
    → PlatformAdminAuditService
    → LoadPlatformAuditLogPort (interface)
    → PlatformAuditPersistenceAdapter (impl)
    → PlatformAuditLogJpaRepository
    → platform.platform_audit_log table
```

## Known Constraints

- Audit events are read-only (immutable log); no deletion endpoint exists by design.
- The `countBetween` / `countSuspiciousBetween` methods use `BETWEEN` (inclusive bounds). Clock skew under 1 second is acceptable for dashboard KPIs.
- Maximum 200 events returned per query. For full exports use the compliance export endpoint.
