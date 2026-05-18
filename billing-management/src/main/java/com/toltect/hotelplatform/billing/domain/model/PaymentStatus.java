package com.toltect.hotelplatform.billing.domain.model;

public enum PaymentStatus {
    PENDING,
    SUCCESS,
    FAILED,
    PARTIALLY_REFUNDED,
    REFUNDED,
    CANCELLED
}
