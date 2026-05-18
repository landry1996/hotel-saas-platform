package com.toltect.hotelplatform.event.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record EventBooking(
        UUID id,
        UUID eventId,
        UUID guestId,
        int seats,
        EventBookingStatus status,
        OffsetDateTime bookedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
