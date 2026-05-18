package com.toltect.hotelplatform.technical.hibernate;

import com.toltect.hotelplatform.technical.multitenancy.properties.MultiTenantProperties;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.Map;

@Configuration
public class HibernateMultiTenantConfiguration {

    @Bean
    public MultiTenantConnectionProvider<String> multiTenantConnectionProvider(DataSource dataSource,
                                                                               MultiTenantProperties properties) {
        return new SchemaMultiTenantConnectionProvider(dataSource, properties.getDefaultSchema());
    }

    @Bean
    public SchemaCurrentTenantIdentifierResolver currentTenantIdentifierResolver(MultiTenantProperties properties) {
        return new SchemaCurrentTenantIdentifierResolver(properties);
    }

    @Bean
    public HibernatePropertiesCustomizer hibernatePropertiesCustomizer(
            MultiTenantConnectionProvider<String> multiTenantConnectionProvider,
            SchemaCurrentTenantIdentifierResolver currentTenantIdentifierResolver) {
        return hibernateProperties -> {
            hibernateProperties.put(AvailableSettings.MULTI_TENANT_CONNECTION_PROVIDER, multiTenantConnectionProvider);
            hibernateProperties.put(AvailableSettings.MULTI_TENANT_IDENTIFIER_RESOLVER, currentTenantIdentifierResolver);
        };
    }
}
