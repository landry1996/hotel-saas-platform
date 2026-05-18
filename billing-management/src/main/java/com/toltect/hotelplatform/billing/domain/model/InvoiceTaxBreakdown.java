package com.toltect.hotelplatform.billing.domain.model;

import java.math.BigDecimal;

public record InvoiceTaxBreakdown(
        BigDecimal amountHt,
        BigDecimal taxAmount,
        BigDecimal amountTtc
) {
}
