package com.toltect.hotelplatform.journey.application.dto;

import com.toltect.hotelplatform.journey.domain.model.DigitalCheckOutStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DigitalCheckOutDto(
        UUID id,
        UUID reservationId,
        UUID guestId,
        DigitalCheckOutStatus status,
        OffsetDateTime requestedCheckoutTime,
        String feedbackNote,
        OffsetDateTime requestedAt,
        OffsetDateTime confirmedAt,
        OffsetDateTime createdAt
) {}
