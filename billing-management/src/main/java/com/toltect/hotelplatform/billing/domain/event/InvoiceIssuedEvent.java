package com.toltect.hotelplatform.billing.domain.event;

import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record InvoiceIssuedEvent(
        UUID invoiceId,
        UUID stayId,
        String invoiceNumber,
        BigDecimal amountHt,
        BigDecimal amountTax,
        BigDecimal amountTtc,
        String currency,
        Instant occurredAt
) implements DomainEvent {
}
