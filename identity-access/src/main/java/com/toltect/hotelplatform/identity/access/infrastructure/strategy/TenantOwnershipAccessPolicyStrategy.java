package com.toltect.hotelplatform.identity.access.infrastructure.strategy;

import com.toltect.hotelplatform.identity.access.domain.model.AccessDecision;
import com.toltect.hotelplatform.identity.access.domain.model.PermissionContext;
import com.toltect.hotelplatform.identity.access.domain.strategy.AccessPolicyStrategy;

public class TenantOwnershipAccessPolicyStrategy implements AccessPolicyStrategy {
    @Override
    public AccessDecision evaluate(PermissionContext context) {
        return context.owner() ? AccessDecision.allow() : AccessDecision.denied("OWNER_REQUIRED");
    }
}
