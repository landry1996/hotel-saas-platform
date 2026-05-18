package com.toltect.hotelplatform.journey.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DigitalCheckOut(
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
