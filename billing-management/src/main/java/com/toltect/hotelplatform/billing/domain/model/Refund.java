package com.toltect.hotelplatform.billing.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record Refund(
        UUID id,
        UUID paymentId,
        String reference,
        BigDecimal amount,
        String currency,
        String reason,
        OffsetDateTime refundedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
