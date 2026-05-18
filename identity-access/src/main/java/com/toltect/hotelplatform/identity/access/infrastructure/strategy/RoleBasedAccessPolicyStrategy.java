package com.toltect.hotelplatform.identity.access.infrastructure.strategy;

import com.toltect.hotelplatform.identity.access.domain.model.AccessDecision;
import com.toltect.hotelplatform.identity.access.domain.model.PermissionContext;
import com.toltect.hotelplatform.identity.access.domain.strategy.AccessPolicyStrategy;

public class RoleBasedAccessPolicyStrategy implements AccessPolicyStrategy {
    @Override
    public AccessDecision evaluate(PermissionContext context) {
        if (context.roleCodes().contains("OWNER") || context.roleCodes().contains("ADMIN") || context.roleCodes().contains("MANAGER")) {
            return AccessDecision.allow();
        }
        return AccessDecision.denied("ROLE_POLICY_DENIED");
    }
}
