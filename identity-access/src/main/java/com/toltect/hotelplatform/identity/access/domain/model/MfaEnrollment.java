package com.toltect.hotelplatform.identity.access.domain.model;

import java.time.Instant;
import java.util.UUID;

public record MfaEnrollment(
        UUID id,
        UUID userId,
        MfaMethod method,
        String secret,
        boolean verified,
        Instant enrolledAt,
        Instant verifiedAt
) {
}
