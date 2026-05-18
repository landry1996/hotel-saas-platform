# Platform persistence and tenant provisioning

This iteration adds the first production-oriented platform persistence layer while keeping the original modular skeleton intact.

## What was added

- Real JPA entities in `platform-core` for:
  - `platform.tenant`
  - `platform.tenant_domain`
  - `platform.tenant_branding`
  - `platform.platform_user`
  - `platform.tenant_membership`
  - `platform.provisioning_log`
- Spring Data repositories for platform persistence.
- A database-backed `TenantDirectoryService` used by domain/header/JWT tenant resolution.
- A query endpoint: `GET /api/platform/tenants`.
- A provisioning service in `tenant-provisioning` that:
  - creates the tenant row,
  - creates the main domain,
  - creates the owner membership,
  - creates the tenant schema,
  - runs Flyway migrations inside the tenant schema,
  - writes to `platform.provisioning_log`.
- A provisioning endpoint: `POST /api/platform/provisioning/tenants`.

## Why this is the right next step

This keeps the architecture in a modular-monolith shape while replacing placeholders with useful platform code.

The persistence layer now supports a real tenant directory backed by PostgreSQL instead of only the in-memory seed list.

The provisioning flow demonstrates the main lifecycle expected by a SaaS hotel platform:

1. platform admin creates a hotel tenant,
2. platform persists metadata in schema `platform`,
3. platform creates the dedicated tenant schema,
4. Flyway migrates the tenant schema with a minimal hotel template,
5. the new tenant becomes resolvable by domain and tenant code.

## Important note

The owner user is created with a temporary identity placeholder so provisioning can succeed before the full KYC/onboarding flow is completed.
This should later be replaced by a proper onboarding + verification workflow.
