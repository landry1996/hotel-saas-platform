package com.toltect.hotelplatform.loyalty.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record PointsTransaction(
        UUID id,
        UUID accountId,
        PointsTransactionType type,
        int points,
        String referenceId,
        String description,
        OffsetDateTime transactedAt,
        OffsetDateTime createdAt
) {}
