package com.toltect.hotelplatform.tenant.provisioning.infrastructure.config;

import com.toltect.hotelplatform.tenant.provisioning.infrastructure.flyway.TenantSchemaMigrationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Provisions the two dev tenant schemas on first startup when running with the docker or local
 * profile. Safe to run on every restart — each schema is skipped if it already exists.
 */
@Component
@Profile({"docker", "local"})
public class DevTenantSchemaInitializer {

    private static final Logger log = LoggerFactory.getLogger(DevTenantSchemaInitializer.class);

    private static final List<String> DEV_SCHEMAS = List.of("htl_royal_palm", "htl_sunset_mauritius");

    private final TenantSchemaMigrationService migrationService;
    private final JdbcTemplate jdbcTemplate;

    public DevTenantSchemaInitializer(TenantSchemaMigrationService migrationService,
                                      JdbcTemplate jdbcTemplate) {
        this.migrationService = migrationService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @EventListener(ContextRefreshedEvent.class)
    public void provisionDevSchemas() {
        for (String schema : DEV_SCHEMAS) {
            if (schemaExists(schema)) {
                log.debug("[DEV] Tenant schema '{}' already exists — skipping", schema);
            } else {
                log.info("[DEV] Provisioning tenant schema '{}'", schema);
                migrationService.provisionSchema(schema);
                log.info("[DEV] Tenant schema '{}' provisioned successfully", schema);
            }
        }
    }

    private boolean schemaExists(String schema) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM information_schema.schemata WHERE schema_name = ?",
                Integer.class, schema);
        return count != null && count > 0;
    }
}
