package com.toltect.hotelplatform.billing.infrastructure.strategy;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UuidRefundReferenceGenerationStrategy {
    public String nextReference() {
        return "RF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
