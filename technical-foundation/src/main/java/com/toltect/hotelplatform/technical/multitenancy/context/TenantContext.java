package com.toltect.hotelplatform.technical.multitenancy.context;

import java.util.Objects;

public record TenantContext(String tenantCode, String schemaName, TenantSource source) {

    public TenantContext {
        tenantCode = Objects.requireNonNull(tenantCode, "tenantCode must not be null");
        schemaName = Objects.requireNonNull(schemaName, "schemaName must not be null");
        source = Objects.requireNonNull(source, "source must not be null");
    }

    public static TenantContext platform(String schemaName) {
        return new TenantContext("platform", schemaName, TenantSource.DEFAULT);
    }
}
