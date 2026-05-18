package com.toltect.hotelplatform.identity.access.infrastructure.strategy;

import com.toltect.hotelplatform.identity.access.domain.model.PermissionContext;
import com.toltect.hotelplatform.identity.access.domain.model.PermissionGrant;
import com.toltect.hotelplatform.identity.access.domain.strategy.FineGrainedPermissionPolicyStrategy;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ModulePermissionPolicyStrategy implements FineGrainedPermissionPolicyStrategy {
    @Override
    public boolean supports(PermissionContext context) {
        return context.resource() != null && context.action() != null;
    }

    @Override
    public boolean isGranted(PermissionContext context, List<PermissionGrant> grants) {
        return grants.stream().anyMatch(grant ->
                grant.enabled()
                        && grant.module().name().equalsIgnoreCase(context.resource())
                        && grant.action().name().equalsIgnoreCase(context.action())
        );
    }
}
