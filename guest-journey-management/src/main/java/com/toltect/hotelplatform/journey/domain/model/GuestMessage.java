package com.toltect.hotelplatform.journey.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record GuestMessage(
        UUID id,
        UUID guestId,
        UUID stayId,
        MessageDirection direction,
        String content,
        MessageStatus status,
        UUID parentMessageId,
        OffsetDateTime sentAt,
        OffsetDateTime readAt,
        OffsetDateTime createdAt
) {}
