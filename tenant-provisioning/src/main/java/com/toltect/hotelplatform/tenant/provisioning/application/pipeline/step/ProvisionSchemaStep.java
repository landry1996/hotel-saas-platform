package com.toltect.hotelplatform.tenant.provisioning.application.pipeline.step;

import com.toltect.hotelplatform.tenant.provisioning.application.pipeline.ProvisioningContext;
import com.toltect.hotelplatform.tenant.provisioning.application.pipeline.TenantProvisioningStep;
import com.toltect.hotelplatform.tenant.provisioning.infrastructure.flyway.TenantSchemaMigrationService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class ProvisionSchemaStep implements TenantProvisioningStep {
    private final JdbcTemplate jdbcTemplate;
    private final TenantSchemaMigrationService tenantSchemaMigrationService;

    public ProvisionSchemaStep(JdbcTemplate jdbcTemplate, TenantSchemaMigrationService tenantSchemaMigrationService) {
        this.jdbcTemplate = jdbcTemplate;
        this.tenantSchemaMigrationService = tenantSchemaMigrationService;
    }

    @Override public int order() { return 50; }

    @Override
    public void execute(ProvisioningContext context) {
        jdbcTemplate.execute("CREATE SCHEMA IF NOT EXISTS \"" + context.schemaName() + "\"");
        tenantSchemaMigrationService.provisionSchema(context.schemaName());
    }

    @Override
    public void compensate(ProvisioningContext context) {
        if (context.schemaName() != null) jdbcTemplate.execute("DROP SCHEMA IF EXISTS \"" + context.schemaName() + "\" CASCADE");
    }
}
