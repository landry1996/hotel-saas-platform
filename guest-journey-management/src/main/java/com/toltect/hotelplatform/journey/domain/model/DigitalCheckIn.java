package com.toltect.hotelplatform.journey.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DigitalCheckIn(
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
