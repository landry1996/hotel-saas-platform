package com.toltect.hotelplatform.billing.domain.strategy;

import com.toltect.hotelplatform.billing.domain.model.InvoiceTaxBreakdown;

import java.math.BigDecimal;

public interface TaxCalculationStrategy {
    InvoiceTaxBreakdown calculate(BigDecimal amountHt);
}
