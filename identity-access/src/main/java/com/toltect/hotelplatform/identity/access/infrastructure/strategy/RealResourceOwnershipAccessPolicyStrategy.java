package com.toltect.hotelplatform.identity.access.infrastructure.strategy;

import com.toltect.hotelplatform.identity.access.domain.model.AccessDecision;
import com.toltect.hotelplatform.identity.access.domain.model.PermissionContext;
import com.toltect.hotelplatform.identity.access.domain.strategy.AccessPolicyStrategy;

/**
 * Expected resource format examples:
 * RESERVATION:tenantId:ownerUserId:reservationId
 * ACCOUNTING_PERIOD:tenantId:departmentCode:periodId
 */
public class RealResourceOwnershipAccessPolicyStrategy implements AccessPolicyStrategy {
    @Override
    public AccessDecision evaluate(PermissionContext context) {
        if (context.resource() == null || context.resource().isBlank()) {
            return AccessDecision.allow();
        }
        String[] parts = context.resource().split(":");
        if (parts.length < 4) {
            return AccessDecision.allow();
        }
        if ("OWNER".equalsIgnoreCase(parts[2])) {
            return context.owner() ? AccessDecision.allow() : AccessDecision.denied("RESOURCE_OWNER_REQUIRED");
        }
        try {
            java.util.UUID ownerUserId = java.util.UUID.fromString(parts[2]);
            return ownerUserId.equals(context.userId()) || context.owner()
                    ? AccessDecision.allow()
                    : AccessDecision.denied("RESOURCE_INSTANCE_OWNERSHIP_DENIED");
        } catch (IllegalArgumentException ignore) {
            return AccessDecision.allow();
        }
    }
}
