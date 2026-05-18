package com.toltect.hotelplatform.platform.core.domain.model;

import java.time.Instant;
import java.util.UUID;

public record SupportAccessRequest(
        UUID id,
        UUID requesterUserId,
        UUID tenantId,
        SupportAccessScope scope,
        String justification,
        SupportAccessStatus status,
        boolean readOnly,
        boolean sensitiveDataAllowed,
        UUID approvedByUserId,
        UUID rejectedByUserId,
        Instant expiresAt,
        Instant revokedAt,
        UUID revokedByUserId,
        String reviewerNote,
        Instant createdAt,
        Instant updatedAt
) {

    public boolean isActive() {
        return status == SupportAccessStatus.APPROVED
                && (expiresAt == null || expiresAt.isAfter(Instant.now()));
    }

    public boolean isExpired() {
        return status == SupportAccessStatus.APPROVED
                && expiresAt != null && expiresAt.isBefore(Instant.now());
    }
}
