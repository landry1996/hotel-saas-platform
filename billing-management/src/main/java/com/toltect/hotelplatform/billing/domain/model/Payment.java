package com.toltect.hotelplatform.billing.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record Payment(
        UUID id,
        UUID reservationId,
        String reference,
        OffsetDateTime paidAt,
        BigDecimal amount,
        String currency,
        PaymentMethod method,
        PaymentStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
