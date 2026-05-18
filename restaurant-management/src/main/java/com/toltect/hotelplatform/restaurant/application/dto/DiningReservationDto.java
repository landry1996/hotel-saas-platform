package com.toltect.hotelplatform.restaurant.application.dto;

import com.toltect.hotelplatform.restaurant.domain.model.DiningReservationStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DiningReservationDto(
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
