package com.toltect.hotelplatform.billing.domain.event;

import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RefundRegisteredEvent(
        UUID refundId,
        UUID paymentId,
        String reference,
        BigDecimal amount,
        String currency,
        String reason,
        Instant occurredAt
) implements DomainEvent {
}
