package com.toltect.hotelplatform.identity.access.domain.model;

import java.time.Instant;
import java.util.UUID;

public record UserSession(
        UUID id,
        UUID userId,
        UUID tenantId,
        String refreshTokenFamilyId,
        String ipAddress,
        String userAgent,
        String deviceName,
        Instant createdAt,
        Instant lastSeenAt,
        Instant expiresAt,
        boolean revoked,
        Instant revokedAt,
        String revokeReason
) {}
