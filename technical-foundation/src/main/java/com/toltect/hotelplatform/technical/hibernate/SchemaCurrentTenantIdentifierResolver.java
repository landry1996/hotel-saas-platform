package com.toltect.hotelplatform.technical.hibernate;

import com.toltect.hotelplatform.technical.multitenancy.context.TenantContextHolder;
import com.toltect.hotelplatform.technical.multitenancy.properties.MultiTenantProperties;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;

public class SchemaCurrentTenantIdentifierResolver implements CurrentTenantIdentifierResolver<String> {

    private final MultiTenantProperties properties;

    public SchemaCurrentTenantIdentifierResolver(MultiTenantProperties properties) {
        this.properties = properties;
    }

    @Override
    public String resolveCurrentTenantIdentifier() {
        String schemaName = TenantContextHolder.getSchemaName();
        return schemaName != null ? schemaName : properties.getDefaultSchema();
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}
