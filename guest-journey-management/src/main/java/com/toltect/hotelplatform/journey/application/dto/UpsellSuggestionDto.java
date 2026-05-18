package com.toltect.hotelplatform.journey.application.dto;

import com.toltect.hotelplatform.journey.domain.model.UpsellStatus;
import com.toltect.hotelplatform.journey.domain.model.UpsellType;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record UpsellSuggestionDto(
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
