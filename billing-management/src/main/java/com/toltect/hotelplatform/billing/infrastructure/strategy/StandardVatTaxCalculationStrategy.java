package com.toltect.hotelplatform.billing.infrastructure.strategy;

import com.toltect.hotelplatform.billing.domain.model.InvoiceTaxBreakdown;
import com.toltect.hotelplatform.billing.domain.strategy.TaxCalculationStrategy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class StandardVatTaxCalculationStrategy implements TaxCalculationStrategy {

    private final BigDecimal vatRate;

    public StandardVatTaxCalculationStrategy(@Value("${app.billing.vat-rate:0.15}") BigDecimal vatRate) {
        this.vatRate = vatRate;
    }

    @Override
    public InvoiceTaxBreakdown calculate(BigDecimal amountHt) {
        BigDecimal taxAmount = amountHt.multiply(vatRate).setScale(4, RoundingMode.HALF_UP);
        return new InvoiceTaxBreakdown(amountHt, taxAmount, amountHt.add(taxAmount));
    }
}
