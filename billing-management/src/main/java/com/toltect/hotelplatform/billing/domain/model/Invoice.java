package com.toltect.hotelplatform.billing.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record Invoice(
        UUID id,
        UUID stayId,
        String invoiceNumber,
        OffsetDateTime issuedAt,
        BigDecimal amountHt,
        BigDecimal amountTva,
        BigDecimal amountTtc,
        String currency,
        InvoiceStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
