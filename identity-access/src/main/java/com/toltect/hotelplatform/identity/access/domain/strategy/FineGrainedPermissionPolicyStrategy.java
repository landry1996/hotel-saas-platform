package com.toltect.hotelplatform.identity.access.domain.strategy;

import com.toltect.hotelplatform.identity.access.domain.model.PermissionGrant;
import com.toltect.hotelplatform.identity.access.domain.model.PermissionContext;

import java.util.List;

public interface FineGrainedPermissionPolicyStrategy {
    boolean supports(PermissionContext context);
    boolean isGranted(PermissionContext context, List<PermissionGrant> grants);
}
