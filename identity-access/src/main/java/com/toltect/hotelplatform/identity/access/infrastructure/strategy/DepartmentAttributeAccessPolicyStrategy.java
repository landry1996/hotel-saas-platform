package com.toltect.hotelplatform.identity.access.infrastructure.strategy;

import com.toltect.hotelplatform.identity.access.domain.model.AccessDecision;
import com.toltect.hotelplatform.identity.access.domain.model.PermissionContext;
import com.toltect.hotelplatform.identity.access.domain.strategy.AccessPolicyStrategy;

import java.util.Set;

public class DepartmentAttributeAccessPolicyStrategy implements AccessPolicyStrategy {
    private final Set<String> allowedDepartments;

    public DepartmentAttributeAccessPolicyStrategy(Set<String> allowedDepartments) {
        this.allowedDepartments = allowedDepartments;
    }

    @Override
    public AccessDecision evaluate(PermissionContext context) {
        return allowedDepartments.contains(context.department())
                ? AccessDecision.allow()
                : AccessDecision.denied("DEPARTMENT_POLICY_DENIED");
    }
}
