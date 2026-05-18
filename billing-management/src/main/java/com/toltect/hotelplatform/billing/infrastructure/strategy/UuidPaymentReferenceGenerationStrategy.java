package com.toltect.hotelplatform.billing.infrastructure.strategy;

import com.toltect.hotelplatform.billing.domain.strategy.PaymentReferenceGenerationStrategy;

import java.util.UUID;

public class UuidPaymentReferenceGenerationStrategy implements PaymentReferenceGenerationStrategy {
    @Override
    public String nextReference() {
        return "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
