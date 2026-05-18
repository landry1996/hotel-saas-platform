package com.toltect.hotelplatform.booking.application.dto;

import com.toltect.hotelplatform.booking.domain.model.StayStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record StayDto(
        UUID id,
        UUID reservationId,
        OffsetDateTime dateCheckInReelle,
        OffsetDateTime dateCheckOutReelle,
        StayStatus statut,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
