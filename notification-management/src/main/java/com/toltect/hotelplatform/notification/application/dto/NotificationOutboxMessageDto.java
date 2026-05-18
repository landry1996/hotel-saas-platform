package com.toltect.hotelplatform.notification.application.dto;

import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.model.NotificationOutboxStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record NotificationOutboxMessageDto(
        UUID id,
        UUID notificationId,
        String eventType,
        NotificationChannel channel,
        String recipient,
        NotificationOutboxStatus status,
        int attemptCount,
        OffsetDateTime nextAttemptAt,
        String lastError,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
