package com.toltect.hotelplatform.identity.access.domain.model;

import java.time.Instant;
import java.util.UUID;

public record ResourcePermissionGrant(
        UUID id,
        UUID tenantId,
        UUID userId,
        ProtectedModule module,
        PermissionAction action,
        String resourceType,
        String resourceId,
        boolean active,
        Instant grantedAt,
        UUID grantedBy
) {}
