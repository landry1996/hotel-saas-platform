package com.toltect.hotelplatform.identity.access.domain.model;

import java.time.Instant;
import java.util.UUID;

public record RefreshToken(
        UUID id,
        UUID userId,
        UUID tenantId,
        String tokenHash,
        String familyId,
        String parentTokenId,
        RefreshTokenStatus status,
        Instant issuedAt,
        Instant expiresAt,
        Instant revokedAt,
        String revokeReason
) {
}
