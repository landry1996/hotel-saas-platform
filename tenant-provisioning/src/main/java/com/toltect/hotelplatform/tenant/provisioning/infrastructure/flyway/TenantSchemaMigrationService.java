package com.toltect.hotelplatform.tenant.provisioning.infrastructure.flyway;

import org.flywaydb.core.Flyway;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;

@Service
public class TenantSchemaMigrationService {

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public TenantSchemaMigrationService(DataSource dataSource) {
        this.dataSource = dataSource;
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    public void provisionSchema(String schemaName) {
        jdbcTemplate.execute("CREATE SCHEMA IF NOT EXISTS \"" + schemaName + "\"");
        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .schemas(schemaName)
                .defaultSchema(schemaName)
                .locations("classpath:db/tenant-template")
                .baselineOnMigrate(true)
                .placeholders(java.util.Map.of("tenantSchema", schemaName))
                .load();
        flyway.migrate();
    }
}
