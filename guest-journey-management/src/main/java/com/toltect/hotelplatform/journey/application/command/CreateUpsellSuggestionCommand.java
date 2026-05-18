package com.toltect.hotelplatform.journey.application.command;

import com.toltect.hotelplatform.journey.domain.model.UpsellType;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CreateUpsellSuggestionCommand(
        UUID guestId,
        UUID reservationId,
        UpsellType type,
        String title,
        String description,
        BigDecimal offerPrice,
        String currency,
        OffsetDateTime expiresAt
) {}
