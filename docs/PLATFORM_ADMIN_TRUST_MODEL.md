# Platform Admin Trust Model

## Role Hierarchy

```
PLATFORM_SUPER_ADMIN        — Full platform control
  ├── PLATFORM_BILLING_ADMIN    — Billing & subscription data (read-only)
  ├── PLATFORM_SECURITY_AUDITOR — Audit logs & compliance reports (read-only)
  └── PLATFORM_SUPPORT          — Scoped, temporary, audited tenant access

TENANT_OWNER                — Primary owner of a hotel tenant
  └── TENANT_ADMIN          — Hotel administrator (full tenant scope)
        └── TENANT_STAFF    — Hotel staff (limited, role-scoped access)
```

## Separation Principles

1. **No implicit cross-level escalation.** Platform roles are resolved at login via the `platform.tenant_membership` table and embedded in the JWT. They do not grant any tenant-scoped domain access by default.
2. **Support access is always explicit.** A `PLATFORM_SUPPORT` agent must request access via `POST /api/platform/admin/support-access/request`. The request must be approved by a `PLATFORM_SUPER_ADMIN` before any tenant interaction is permitted.
3. **All platform actions are audited.** Every sensitive operation writes a row to `platform.platform_audit_log` with actor identity, timestamp, and target. This table is in the `platform` schema and is never tenant-scoped.
4. **Least-privilege by scope.** Support access scopes determine what operations are permitted — the `SupportAccessGuard` enforces this at the service level, not only at the HTTP gateway level.

## Support Access Scopes

| Scope | Read-Only | Sensitive Data | Duration |
|-------|-----------|----------------|---------|
| `TECHNICAL_DIAGNOSTIC` | Yes | No | 8 hours |
| `BOOKING_SUPPORT_READONLY` | Yes | No | 8 hours |
| `BILLING_SUPPORT_READONLY` | Yes | No | 8 hours |
| `INTEGRATION_SUPPORT` | Yes | No | 8 hours |
| `DATA_RESTORE_SUPPORT` | No | No | 8 hours |

Default access duration is 8 hours after approval. Early revocation is always possible by any `PLATFORM_SUPER_ADMIN`.

## What Platform Roles Can Do

| Capability | SUPER_ADMIN | SUPPORT | BILLING_ADMIN | SECURITY_AUDITOR |
|-----------|:-----------:|:-------:|:-------------:|:----------------:|
| List/view all tenants | ✅ | ✅ | ✅ | ✅ |
| View billing overview | ✅ | ❌ | ✅ | ❌ |
| View platform audit log | ✅ | ❌ | ❌ | ✅ |
| Request support access | ✅ | ✅ | ❌ | ❌ |
| Approve/reject support access | ✅ | ❌ | ❌ | ❌ |
| Revoke support access | ✅ | ✅ (own) | ❌ | ❌ |
| Suspend a tenant | ✅ | ❌ | ❌ | ❌ |
| Manage platform users | ✅ | ❌ | ❌ | ❌ |

## What NEVER Happens

- **No "login as tenant user"**: There is no impersonation flow. Platform support agents interact with tenant data only through the bounded support access scopes with explicit audit trails.
- **No PII in admin APIs**: `TenantAdminSummaryDto` and `TenantBillingAdminDto` are designed to expose operational data without guest or staff PII.
- **No platform role in tenant JWT context**: Platform roles are included in the JWT but are resolved from the `platform` schema; they are not stored in any tenant schema.

## Security Filter Chain

```
Request
  → TenantResolutionFilter     (resolves X-Tenant-Code header / domain / JWT)
  → JwtAuthenticationFilter    (validates token, populates SecurityContext)
  → SecurityFilterChain rules  (URL-level: /api/platform/admin/** requires PLATFORM_* role)
  → @PreAuthorize              (method-level: fine-grained per controller method)
  → SupportAccessGuard         (runtime: verifies active, non-expired grant for support flows)
```

## Audit Events

All platform-level events are written to `platform.platform_audit_log`:

| Event Type | Trigger |
|-----------|---------|
| `SUPPORT_ACCESS_REQUESTED` | Support agent requests tenant access |
| `SUPPORT_ACCESS_APPROVED` | Super admin approves a request |
| `SUPPORT_ACCESS_REJECTED` | Super admin rejects a request |
| `SUPPORT_ACCESS_REVOKED` | Access revoked before expiry |

## Database Tables (platform schema)

```sql
platform.platform_audit_log     — Immutable audit log, platform scope only
platform.support_access_request — Support access lifecycle
platform.tenant_membership      — role_code: PLATFORM_* or TENANT_*
```

Both `platform_audit_log` and `support_access_request` are annotated with
`@Table(schema = "platform")` in their JPA entities, ensuring they are never
written to a tenant schema regardless of the active `TenantContextHolder`.
