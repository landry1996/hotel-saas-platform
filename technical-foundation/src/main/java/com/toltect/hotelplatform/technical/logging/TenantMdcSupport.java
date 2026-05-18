package com.toltect.hotelplatform.technical.logging;

import com.toltect.hotelplatform.technical.multitenancy.context.TenantContext;
import org.slf4j.MDC;

import java.util.UUID;

public final class TenantMdcSupport {

    public static final String TENANT_CODE_KEY = "tenant_code";
    public static final String TENANT_SCHEMA_KEY = "tenant_schema";
    public static final String REQUEST_ID_KEY = "request_id";

    private TenantMdcSupport() {
    }

    public static void bind(TenantContext tenantContext) {
        MDC.put(TENANT_CODE_KEY, tenantContext.tenantCode());
        MDC.put(TENANT_SCHEMA_KEY, tenantContext.schemaName());
    }

    public static void ensureRequestId() {
        if (MDC.get(REQUEST_ID_KEY) == null) {
            MDC.put(REQUEST_ID_KEY, UUID.randomUUID().toString());
        }
    }

    public static void clear() {
        MDC.remove(TENANT_CODE_KEY);
        MDC.remove(TENANT_SCHEMA_KEY);
        MDC.remove(REQUEST_ID_KEY);
    }
}
