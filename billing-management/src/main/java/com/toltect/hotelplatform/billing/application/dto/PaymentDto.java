package com.toltect.hotelplatform.billing.application.dto;

import com.toltect.hotelplatform.billing.domain.model.PaymentMethod;
import com.toltect.hotelplatform.billing.domain.model.PaymentStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PaymentDto(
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
