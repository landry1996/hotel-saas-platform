package com.toltect.hotelplatform.loyalty.application.dto;

import com.toltect.hotelplatform.loyalty.domain.model.LoyaltyTier;

import java.time.OffsetDateTime;
import java.util.UUID;

public record LoyaltyAccountDto(
        UUID id,
        UUID guestId,
        String memberNumber,
        LoyaltyTier tier,
        int pointsBalance,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
