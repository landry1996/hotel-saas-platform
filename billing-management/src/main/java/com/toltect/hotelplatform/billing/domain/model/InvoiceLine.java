package com.toltect.hotelplatform.billing.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record InvoiceLine(
        UUID id,
        UUID invoiceId,
        String lineCode,
        String label,
        BigDecimal quantity,
        BigDecimal unitPrice,
        BigDecimal taxRate,
        BigDecimal amountHt,
        BigDecimal amountTax,
        BigDecimal amountTtc,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
