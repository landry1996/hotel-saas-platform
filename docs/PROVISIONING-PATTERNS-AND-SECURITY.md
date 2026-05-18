# Provisioning patterns and security additions

This iteration adds the main patterns needed to keep the skeleton evolutive and safer in production.

## Added patterns

### Strategy
- `SchemaNameStrategy`
- `OwnerIdentityDocumentTypeStrategy`

### Pipeline / Chain of Responsibility
- `ValidateTenantProvisioningStep`
- `CreatePlatformUserStep`
- `CreateTenantAggregateStep`
- `CreateMembershipStep`
- `ProvisionSchemaStep`
- `LogProvisioningStep`

### Compensation / rollback
`TenantProvisioningRollbackManager` runs compensations in reverse order when a late step fails.

### Facade / orchestrator
`TenantProvisioningOrchestrator` is the single entry point for provisioning.

### Adapter
- `PlatformAuthenticationAdapter`
- `BcryptHashPasswordAdapter`

## Functional upgrades
- Real platform login against `platform_user`
- BCrypt password hashing for the first owner account
- Tenant membership role resolution during login
- Basic tenant-side JPA entities for guest, inventory, and booking modules
