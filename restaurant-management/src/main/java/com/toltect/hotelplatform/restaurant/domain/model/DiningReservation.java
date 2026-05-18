package com.toltect.hotelplatform.restaurant.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DiningReservation(
        UUID id,
        UUID tableId,
        UUID guestId,
        int partySize,
        DiningReservationStatus status,
        OffsetDateTime reservedAt,
        String specialRequests,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
