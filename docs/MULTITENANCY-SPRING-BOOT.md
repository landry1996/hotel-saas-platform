# Multi-tenant Spring Boot foundation

This iteration adds the runtime multi-tenant foundation while keeping the original module layout.

## Added building blocks

- `TenantContextHolder` with schema and tenant code propagation
- domain/header/JWT tenant resolution chain
- `TenantResolutionFilter` to bind and clear context safely for each request
- Hibernate schema-based tenant selection with `CurrentTenantIdentifierResolver`
- `MultiTenantConnectionProvider` using PostgreSQL `search_path`
- `TenantAwareTaskDecorator` for `@Async`
- JWT token service and authentication filter
- sample in-memory tenant directory in `platform-core`
- sample `/api/platform/auth/token` and `/api/system/context` endpoints

## Typical flow

1. Incoming request reaches `TenantResolutionFilter`
2. Tenant is resolved from domain, then header, then JWT
3. Tenant is written into `TenantContextHolder` and MDC
4. Hibernate obtains the schema name from the current tenant resolver
5. PostgreSQL connection runs `SET search_path TO <tenant_schema>, public`
6. The request finishes and the context is cleared in `finally`

## Important note

The tenant directory implementation is intentionally simple and lives in memory.
For production, replace it with a persistence adapter backed by `platform.tenant` and `platform.tenant_domain`.
