package com.toltect.hotelplatform.property.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PropertyLoyaltyPolicy(
        UUID id,
        UUID groupId,
        CrossPropertyPolicyType policyType,
        BigDecimal earnMultiplier,
        BigDecimal redeemMultiplier,
        OffsetDateTime effectiveFrom,
        OffsetDateTime effectiveTo,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public boolean isActive() {
        OffsetDateTime now = OffsetDateTime.now();
        return !effectiveFrom.isAfter(now)
                && (effectiveTo == null || effectiveTo.isAfter(now));
    }
}
