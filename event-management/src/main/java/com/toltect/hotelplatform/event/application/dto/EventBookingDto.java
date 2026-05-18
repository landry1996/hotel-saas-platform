package com.toltect.hotelplatform.event.application.dto;

import com.toltect.hotelplatform.event.domain.model.EventBookingStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record EventBookingDto(
        UUID id,
        UUID eventId,
        UUID guestId,
        int seats,
        EventBookingStatus status,
        OffsetDateTime bookedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
