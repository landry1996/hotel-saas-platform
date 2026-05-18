package com.toltect.hotelplatform.identity.access.application.dto;

import java.time.Instant;
import java.util.UUID;

public record UserSessionDto(
        UUID id,
        UUID userId,
        UUID tenantId,
        String deviceName,
        String ipAddress,
        String userAgent,
        Instant createdAt,
        Instant lastSeenAt,
        Instant expiresAt,
        boolean revoked
) {}
