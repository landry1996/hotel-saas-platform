package com.toltect.hotelplatform.identity.access.infrastructure.strategy;

import com.toltect.hotelplatform.identity.access.domain.model.AccessDecision;
import com.toltect.hotelplatform.identity.access.domain.model.PermissionContext;
import com.toltect.hotelplatform.identity.access.domain.strategy.AccessPolicyStrategy;

public class RealDepartmentScopedAccessPolicyStrategy implements AccessPolicyStrategy {
    @Override
    public AccessDecision evaluate(PermissionContext context) {
        if (context.resource() == null || context.department() == null) {
            return AccessDecision.allow();
        }
        String[] parts = context.resource().split(":");
        if (parts.length < 4) {
            return AccessDecision.allow();
        }
        if ("ACCOUNTING_PERIOD".equalsIgnoreCase(parts[0]) || "FINANCE_EXPORT".equalsIgnoreCase(parts[0])) {
            String requiredDepartment = parts[2];
            return requiredDepartment.equalsIgnoreCase(context.department()) || context.owner()
                    ? AccessDecision.allow()
                    : AccessDecision.denied("RESOURCE_REAL_DEPARTMENT_POLICY_DENIED");
        }
        return AccessDecision.allow();
    }
}
