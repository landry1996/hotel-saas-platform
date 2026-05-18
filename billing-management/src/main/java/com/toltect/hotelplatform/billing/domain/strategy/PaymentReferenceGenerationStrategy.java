package com.toltect.hotelplatform.billing.domain.strategy;

public interface PaymentReferenceGenerationStrategy {
    String nextReference();
}
