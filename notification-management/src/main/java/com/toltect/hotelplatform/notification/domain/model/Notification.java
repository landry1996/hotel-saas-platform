package com.toltect.hotelplatform.notification.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Notification(
        UUID id,
        String type,
        NotificationChannel channel,
        String recipient,
        String subject,
        String content,
        NotificationStatus status,
        String reference,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
