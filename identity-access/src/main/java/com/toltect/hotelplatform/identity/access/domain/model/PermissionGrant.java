package com.toltect.hotelplatform.identity.access.domain.model;

import java.time.Instant;
import java.util.UUID;

public record PermissionGrant(
        UUID id,
        UUID tenantId,
        UUID userId,
        ProtectedModule module,
        PermissionAction action,
        String scope,
        Instant grantedAt,
        String grantedBy,
        boolean enabled
) {}
