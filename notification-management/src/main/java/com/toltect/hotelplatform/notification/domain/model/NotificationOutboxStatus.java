package com.toltect.hotelplatform.notification.domain.model;

public enum NotificationOutboxStatus {
    PENDING, DISPATCHED, FAILED, RETRY_SCHEDULED, DEAD_LETTER
}
