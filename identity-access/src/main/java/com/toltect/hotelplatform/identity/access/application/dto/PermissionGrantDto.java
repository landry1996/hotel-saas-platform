package com.toltect.hotelplatform.identity.access.application.dto;

import com.toltect.hotelplatform.identity.access.domain.model.PermissionAction;
import com.toltect.hotelplatform.identity.access.domain.model.ProtectedModule;

import java.time.Instant;
import java.util.UUID;

public record PermissionGrantDto(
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
