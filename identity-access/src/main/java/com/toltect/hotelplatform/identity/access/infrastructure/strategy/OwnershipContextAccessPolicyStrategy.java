package com.toltect.hotelplatform.identity.access.infrastructure.strategy;

import com.toltect.hotelplatform.identity.access.domain.model.AccessDecision;
import com.toltect.hotelplatform.identity.access.domain.model.PermissionContext;
import com.toltect.hotelplatform.identity.access.domain.strategy.AccessPolicyStrategy;

import java.util.Set;

public class OwnershipContextAccessPolicyStrategy implements AccessPolicyStrategy {
    private static final Set<String> SENSITIVE_ACTIONS = Set.of("APPROVE", "EXECUTE", "CLOSE", "WRITE");

    @Override
    public AccessDecision evaluate(PermissionContext context) {
        if (context.action() == null) {
            return AccessDecision.allow();
        }
        if (SENSITIVE_ACTIONS.contains(context.action().toUpperCase()) && !context.owner()) {
            return AccessDecision.denied("OWNERSHIP_REQUIRED");
        }
        return AccessDecision.allow();
    }
}
