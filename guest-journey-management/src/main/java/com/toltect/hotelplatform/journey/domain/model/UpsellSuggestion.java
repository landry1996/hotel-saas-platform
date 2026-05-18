package com.toltect.hotelplatform.journey.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record UpsellSuggestion(
        UUID id,
        UUID guestId,
        UUID reservationId,
        UpsellType type,
        String title,
        String description,
        BigDecimal offerPrice,
        String currency,
        UpsellStatus status,
        OffsetDateTime expiresAt,
        OffsetDateTime respondedAt,
        OffsetDateTime createdAt
) {}
