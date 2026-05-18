package com.toltect.hotelplatform.identity.access.domain.strategy;

import com.toltect.hotelplatform.identity.access.domain.model.AccessDecision;
import com.toltect.hotelplatform.identity.access.domain.model.PermissionContext;

public interface AccessPolicyStrategy {
    AccessDecision evaluate(PermissionContext context);
}
