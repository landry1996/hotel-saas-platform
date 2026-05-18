# Block 2: Platform & Identity — Cleanup Report

**Date:** 2026-04-17  
**Modules in scope:** platform-core, identity-access  
**Build status after changes:** `mvn clean install -DskipTests` → **SUCCESS** (all 22 modules)  
**Tests:** identity-access 2/2 pass · platform-core 0 (no test sources) · finance-management 2/2 pass (uses identity-access's `ApprovalActionType`)

---

## Deletions

### `TotpSecretService` — removed entirely

`identity-access/.../application/service/TotpSecretService.java`

This `@Component` generated a TOTP secret using Base64 encoding, which is **incompatible with the RFC 6238 standard** — all TOTP authenticator apps (Google Authenticator, Authy, etc.) expect Base32-encoded secrets. `TotpRfc6238Service.generateSecret()` already uses Base32 correctly and was the actual implementation called by `startTotpEnrollment`. The `TotpSecretService` field existed in `EnterpriseAuthApplicationService` but was never invoked. Removed the class and its dead constructor parameter.

### `SavePermissionGrantPort.disable(Long)` — removed from port and adapter

`identity-access/.../port/out/SavePermissionGrantPort.java`  
`identity-access/.../persistence/PermissionGrantJpaAdapter.java`

The `disable(Long ignored)` method was defined in the port interface and implemented in the adapter with an **empty body** (`{ }`). No caller exists anywhere in the codebase — `PermissionAdministrationService.revoke()` uses `disableByBusinessKey()` exclusively. The `Long ignored` parameter name itself signals that the method was a placeholder. Both removed.

---

## Real integrations completed

### TOTP enrollment now returns otpauth URI and QR code

**`TotpEnrollmentDto`**: added `otpauthUri` and `qrCodeBase64` fields.

**`EnterpriseAuthApplicationService.startTotpEnrollment()`**: wires the full TOTP flow end-to-end:
1. `TotpRfc6238Service.generateSecret()` — generates a Base32 RFC 6238 secret
2. `TotpRfc6238Service.buildOtpAuthUri()` — constructs the `otpauth://totp/...` URI
3. `TotpQrCodeService.toBase64Png()` — encodes the URI as a Base64 PNG for display in the enrollment UI

`TotpQrCodeService` was previously injected but never called (dead dependency). It is now live. The `confirmTotpEnrollment` response returns `null` for the QR fields — confirming enrollment does not need to re-display setup material.

**Before:**
```json
{ "userId": "...", "secret": "...", "verified": false }
```

**After:**
```json
{ "userId": "...", "secret": "...", "verified": false, "otpauthUri": "otpauth://totp/...", "qrCodeBase64": "iVBORw0..." }
```

### `ResourcePermissionController` — typed return values

Previously `grant()` and `list()` returned `Object`, causing the Jackson serialiser to omit field names at compile-time and stripping OpenAPI schema generation. Both now return `ResourcePermissionGrantDto` and `List<ResourcePermissionGrantDto>` respectively, matching the service's actual return types.

---

## Endpoints — final state

| Module | Method | Path | Notes |
|---|---|---|---|
| platform-core | GET | `/api/platform/tenants` | list tenants |
| identity (legacy) | POST | `/api/platform/auth/login` | simple platform JWT login |
| identity-access IAM | POST | `/api/platform/iam/login` | enterprise login (JWT + session) |
| identity-access IAM | POST | `/api/platform/iam/refresh` | rotate refresh token |
| identity-access IAM | POST | `/api/platform/iam/revoke` | revoke refresh token |
| identity-access IAM | POST | `/api/platform/iam/mfa/totp/start` | enroll TOTP → returns URI + QR code |
| identity-access IAM | POST | `/api/platform/iam/mfa/totp/confirm` | confirm TOTP code |
| identity-access IAM | POST | `/api/platform/iam/authorize` | evaluate access decision |
| identity-access IAM | POST | `/api/platform/iam/permissions` | grant flat permission |
| identity-access IAM | DELETE | `/api/platform/iam/permissions` | revoke flat permission |
| identity-access IAM | GET | `/api/platform/iam/permissions` | list active grants |
| identity-access IAM | POST | `/api/platform/iam/resource-permissions` | grant resource-level permission |
| identity-access IAM | DELETE | `/api/platform/iam/resource-permissions/{grantId}` | revoke resource-level grant |
| identity-access IAM | GET | `/api/platform/iam/resource-permissions` | list resource-level grants |
| identity-access IAM | GET | `/api/platform/iam/sessions` | list active sessions |
| identity-access IAM | POST | `/api/platform/iam/sessions/revoke` | revoke one session |
| identity-access IAM | POST | `/api/platform/iam/sessions/revoke-all` | revoke all sessions |

---

## Decisions kept / not changed

| Item | Decision | Reason |
|---|---|---|
| `ApprovalActionType` enum | kept | Actively used by finance-management approval workflows (`PERIOD_CLOSING`, `REFUND_APPROVAL`, `TENANT_CONFIGURATION_CHANGE`). The subagent audit flagged it as orphan — incorrect. |
| `ProvisioningLogJpaRepository` | kept | Used by `LogProvisioningStep` in tenant-provisioning. Flagged as unused by audit — incorrect. |
| `TenantDomainJpaRepository.existsByFqdnIgnoreCase` | kept | Called by `ValidateTenantProvisioningStep` to prevent duplicate FQDN provisioning. |
| `IdentityAccessModuleConfiguration` | kept | Standard `@ComponentScan` holder — same pattern as every other module. |
| Legacy `AuthController` at `/api/platform/auth/login` | kept | Serves simple platform-user login (no sessions, no MFA); complements the enterprise IAM without overlapping it. Consolidation is a future decision when enterprise IAM is the sole entry point. |

---

## Remaining gaps (for later blocks)

| Gap | Priority |
|---|---|
| `LoadMfaEnrollmentPort` missing — `confirmTotpEnrollment` recreates a new enrollment record instead of loading the existing pending one | High |
| `EnterpriseAuthenticationUseCase` port declares `startTotpEnrollment` but cannot express the QR-only (start) vs. confirm-only flow separation cleanly in the current DTO | Medium |
| CLAUDE.md still documents auth endpoint as `/api/platform/auth/token` (actual: `/api/platform/auth/login`) | Low |
