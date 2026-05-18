package com.toltect.hotelplatform.billing.infrastructure.strategy;

import com.toltect.hotelplatform.billing.domain.strategy.InvoiceNumberGenerationStrategy;

import java.util.UUID;

public class UuidInvoiceNumberGenerationStrategy implements InvoiceNumberGenerationStrategy {
    @Override
    public String nextInvoiceNumber() {
        return "INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
