package com.toltect.hotelplatform.technical.multitenancy.context;

import java.util.Optional;

public final class TenantContextHolder {
    private static final ThreadLocal<TenantContext> TENANT = new ThreadLocal<>();

    private TenantContextHolder() {
    }

    public static void set(TenantContext tenantContext) {
        TENANT.set(tenantContext);
    }

    public static void setTenantId(String tenantId) {
        TENANT.set(new TenantContext(tenantId, tenantId, TenantSource.DEFAULT));
    }

    public static Optional<TenantContext> getContext() {
        return Optional.ofNullable(TENANT.get());
    }

    public static String getTenantId() {
        return getSchemaName();
    }

    public static String getSchemaName() {
        return Optional.ofNullable(TENANT.get())
                .map(TenantContext::schemaName)
                .orElse(null);
    }

    public static String getTenantCode() {
        return Optional.ofNullable(TENANT.get())
                .map(TenantContext::tenantCode)
                .orElse(null);
    }

    public static void clear() {
        TENANT.remove();
    }
}
