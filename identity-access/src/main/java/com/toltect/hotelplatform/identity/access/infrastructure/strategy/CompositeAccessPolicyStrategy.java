package com.toltect.hotelplatform.identity.access.infrastructure.strategy;

import com.toltect.hotelplatform.identity.access.domain.model.AccessDecision;
import com.toltect.hotelplatform.identity.access.domain.model.PermissionContext;
import com.toltect.hotelplatform.identity.access.domain.strategy.AccessPolicyStrategy;

import java.util.List;

public class CompositeAccessPolicyStrategy implements AccessPolicyStrategy {
    private final List<AccessPolicyStrategy> delegates;

    public CompositeAccessPolicyStrategy(List<AccessPolicyStrategy> delegates) {
        this.delegates = delegates;
    }

    @Override
    public AccessDecision evaluate(PermissionContext context) {
        for (AccessPolicyStrategy delegate : delegates) {
            AccessDecision decision = delegate.evaluate(context);
            if (!decision.granted()) {
                return decision;
            }
        }
        return AccessDecision.allow();
    }
}
