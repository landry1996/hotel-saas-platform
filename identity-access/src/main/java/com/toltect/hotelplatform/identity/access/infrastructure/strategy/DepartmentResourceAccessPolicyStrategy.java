package com.toltect.hotelplatform.identity.access.infrastructure.strategy;

import com.toltect.hotelplatform.identity.access.domain.model.AccessDecision;
import com.toltect.hotelplatform.identity.access.domain.model.PermissionContext;
import com.toltect.hotelplatform.identity.access.domain.strategy.AccessPolicyStrategy;

import java.util.Map;

public class DepartmentResourceAccessPolicyStrategy implements AccessPolicyStrategy {
    private final Map<String, String> departmentByResourcePrefix;

    public DepartmentResourceAccessPolicyStrategy(Map<String, String> departmentByResourcePrefix) {
        this.departmentByResourcePrefix = departmentByResourcePrefix;
    }

    @Override
    public AccessDecision evaluate(PermissionContext context) {
        if (context.resource() == null || context.department() == null) {
            return AccessDecision.allow();
        }
        return departmentByResourcePrefix.entrySet().stream()
                .filter(entry -> context.resource().toUpperCase().startsWith(entry.getKey()))
                .findFirst()
                .map(entry -> entry.getValue().equalsIgnoreCase(context.department())
                        ? AccessDecision.allow()
                        : AccessDecision.denied("RESOURCE_DEPARTMENT_POLICY_DENIED"))
                .orElseGet(AccessDecision::allow);
    }
}
