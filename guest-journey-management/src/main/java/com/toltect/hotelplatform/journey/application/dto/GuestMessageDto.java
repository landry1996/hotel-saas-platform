package com.toltect.hotelplatform.journey.application.dto;

import com.toltect.hotelplatform.journey.domain.model.MessageDirection;
import com.toltect.hotelplatform.journey.domain.model.MessageStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record GuestMessageDto(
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
