package com.toltect.hotelplatform.billing.application.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record RefundDto(
        UUID id,
        UUID paymentId,
        String reference,
        BigDecimal amount,
        String reason,
        OffsetDateTime refundedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
