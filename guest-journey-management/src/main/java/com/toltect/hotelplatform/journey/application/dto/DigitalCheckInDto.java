package com.toltect.hotelplatform.journey.application.dto;

import com.toltect.hotelplatform.journey.domain.model.DigitalCheckInStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DigitalCheckInDto(
        UUID id,
        UUID reservationId,
        UUID guestId,
        DigitalCheckInStatus status,
        OffsetDateTime estimatedArrivalTime,
        boolean documentVerified,
        String preferenceNotes,
        OffsetDateTime submittedAt,
        OffsetDateTime confirmedAt,
        OffsetDateTime createdAt
) {}
