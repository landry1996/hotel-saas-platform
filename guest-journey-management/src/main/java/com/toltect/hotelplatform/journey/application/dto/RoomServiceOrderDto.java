package com.toltect.hotelplatform.journey.application.dto;

import com.toltect.hotelplatform.journey.domain.model.RoomServiceOrderStatus;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record RoomServiceOrderDto(
        UUID id,
        UUID guestId,
        UUID roomId,
        UUID reservationId,
        List<RoomServiceItemDto> items,
        RoomServiceOrderStatus status,
        String deliveryNotes,
        OffsetDateTime requestedAt,
        OffsetDateTime confirmedAt,
        OffsetDateTime deliveredAt,
        OffsetDateTime createdAt
) {}
