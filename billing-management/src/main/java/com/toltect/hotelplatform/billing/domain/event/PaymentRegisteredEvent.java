package com.toltect.hotelplatform.billing.domain.event;

import com.toltect.hotelplatform.billing.domain.model.PaymentStatus;
import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentRegisteredEvent(
        UUID paymentId,
        UUID reservationId,
        String reference,
        BigDecimal amount,
        String currency,
        PaymentStatus status,
        Instant occurredAt
) implements DomainEvent {
}
