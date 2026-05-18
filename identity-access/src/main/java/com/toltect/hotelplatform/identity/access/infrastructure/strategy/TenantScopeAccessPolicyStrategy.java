package com.toltect.hotelplatform.identity.access.infrastructure.strategy;

import com.toltect.hotelplatform.identity.access.domain.model.AccessDecision;
import com.toltect.hotelplatform.identity.access.domain.model.PermissionContext;
import com.toltect.hotelplatform.identity.access.domain.strategy.AccessPolicyStrategy;

public class TenantScopeAccessPolicyStrategy implements AccessPolicyStrategy {
    @Override
    public AccessDecision evaluate(PermissionContext context) {
        return context.tenantId() != null
                ? AccessDecision.allow()
                : AccessDecision.denied("TENANT_SCOPE_REQUIRED");
    }
}
