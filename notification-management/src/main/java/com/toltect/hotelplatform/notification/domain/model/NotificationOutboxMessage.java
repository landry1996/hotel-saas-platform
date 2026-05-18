package com.toltect.hotelplatform.notification.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record NotificationOutboxMessage(
        UUID id,
        UUID notificationId,
        String eventType,
        NotificationChannel channel,
        String recipient,
        String subject,
        String content,
        String tenantCode,
        int attemptCount,
        OffsetDateTime nextAttemptAt,
        NotificationOutboxStatus status,
        String lastError,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
