package com.toltect.hotelplatform.notification.application.dto;

import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.model.NotificationStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record NotificationDto(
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
