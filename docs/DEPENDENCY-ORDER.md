# Dependency order and rules

## Allowed dependency direction

- hotel-boot-app -> all modules
- technical-foundation -> shared-kernel
- platform-core -> shared-kernel, technical-foundation
- identity-access -> shared-kernel, technical-foundation, platform-core
- tenant-provisioning -> shared-kernel, technical-foundation, platform-core, identity-access
- business modules -> shared-kernel, technical-foundation
- selected business modules may depend on upstream contracts from platform-core when needed for tenant metadata only
- notification-management and audit-management may be consumed by other modules through ports/events, not direct entity access

## Hard rules

- No business module may access another module's JPA entity directly.
- Inter-module communication uses ports, application services, or events.
- Keep shared-kernel tiny.
- Put all multi-tenant technical plumbing in technical-foundation.
