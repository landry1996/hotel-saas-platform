package com.toltect.hotelplatform.loyalty.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record LoyaltyAccount(
        UUID id,
        UUID guestId,
        String memberNumber,
        LoyaltyTier tier,
        int pointsBalance,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
