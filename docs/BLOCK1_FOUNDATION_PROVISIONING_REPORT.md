# Block 1: Foundation & Provisioning — Cleanup Report

**Date:** 2026-04-17  
**Modules in scope:** shared-kernel, technical-foundation, platform-core, tenant-provisioning, identity-access  
**Build status after changes:** `mvn clean install -DskipTests` → **SUCCESS** (all 22 modules)  
**Test status:** 2 tests pass in identity-access; no tests in tenant-provisioning/platform-core/technical-foundation/shared-kernel

---

## What was deleted

Nothing was deleted. After thorough inspection, every class in the five foundation modules serves a concrete purpose. Specifically:

- `ModuleConfiguration` (tenant-provisioning) and `TechnicalFoundationConfiguration` (technical-foundation) — `@Configuration` + `@ComponentScan` holders; required for explicit component-scan scoping.
- `ObservabilityConfiguration` — `@EnableConfigurationProperties` holder for `ObservabilityProperties` and `OpenTelemetryProperties`; not empty.
- `ProvisioningContext` — pipeline accumulator object threading state across all seven provisioning steps; essential.
- `DomainEventPublisher` (shared-kernel) — port interface; implemented by `SpringDomainEventPublisher` in booking-management and injected by billing-management and finance-management.
- `SecurityFacade` (technical-foundation) — utility for extracting the authenticated principal from `SecurityContextHolder`; used across modules.

---

## What was completed

### EnterpriseAuthApplicationService — indentation fix

`identity-access/src/main/java/.../service/EnterpriseAuthApplicationService.java`

Two method bodies had their first statement at column 0 (no indentation), a copy-paste artifact:

| Method | Before | After |
|---|---|---|
| `startTotpEnrollment` | `String secret = ...` at col 0 | correctly indented at 8 spaces |
| `evaluate` | `PermissionContext context = ...` at col 0 | correctly indented at 8 spaces |

No behavioural change; compilation and test output unchanged.

---

## What was wired (architecture audit)

### identity-access dual-system design — intentional, no conflict

The module contains two parallel authentication sub-systems:

| Sub-system | Package prefix | Endpoint | Purpose |
|---|---|---|---|
| Platform login (A) | `identity.application` / `identity.infrastructure` | `POST /api/platform/auth/login` | Simple JWT login for platform users |
| Enterprise IAM (B) | `identity.access.application` / `identity.access.infrastructure` | `POST /api/platform/iam/login` + TOTP + sessions | Full enterprise auth: MFA, refresh tokens, RBAC/ABAC |

Both inject a `LoadPlatformUserAccountPort`, but these are **different Java interfaces** (different fully-qualified names) and each has a single unambiguous adapter:

- System A: `identity.domain.port.out.LoadPlatformUserAccountPort` ← `PlatformAuthenticationAdapter`
- System B: `identity.access.domain.port.out.LoadPlatformUserAccountPort` ← `PlatformUserAccountAdapter`

Spring resolves by type; there is no ambiguity or conflict. Both systems share the same `identity.domain.model.PlatformUserAccount` domain record and the same `platform-core` JPA layer.

### Provisioning pipeline — fully wired

`TenantProvisioningOrchestrator` collects all `TenantProvisioningStep` beans ordered by `order()`, passes them a shared `ProvisioningContext`, and delegates rollback to `TenantProvisioningRollbackManager`. All 6 steps are Spring `@Component` beans and are discovered automatically.

---

## What remains for later

| Area | Gap | Priority |
|---|---|---|
| tenant-provisioning | No unit tests; provisioning pipeline is untested without a real DB | Medium |
| tenant-provisioning | `CountryAwareOwnerIdentityDocumentTypeStrategy` has no tests; country→document-type mapping is untested | Low |
| identity-access | System A (`AuthController` / `PlatformAuthenticationService`) duplicates basic login logic already covered by System B; candidates for consolidation once System B is the single auth entry point | Low |
| identity-access | `LoadMfaEnrollmentPort` interface does not exist — `EnterpriseAuthApplicationService.confirmTotpEnrollment()` calls `saveMfaEnrollmentPort.save()` to both create and verify enrollment; a read-side port would be needed for proper re-verification flows | Medium |
| shared-kernel | No tests | Low |
| technical-foundation | No tests | Low |
| platform-core | No tests | Low |
| CLAUDE.md | Documents platform auth as `POST /api/platform/auth/token`; actual endpoint is `POST /api/platform/auth/login` | Low |
