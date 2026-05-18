package com.toltect.hotelplatform.loyalty.application.dto;

import com.toltect.hotelplatform.loyalty.domain.model.PointsTransactionType;

import java.time.OffsetDateTime;
import java.util.UUID;

public record PointsTransactionDto(
        UUID id,
        UUID accountId,
        PointsTransactionType type,
        int points,
        String referenceId,
        String description,
        OffsetDateTime transactedAt
) {}
