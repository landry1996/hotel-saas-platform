package com.toltect.hotelplatform.journey.domain.model;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record RoomServiceOrder(
        UUID id,
        UUID guestId,
        UUID roomId,
        UUID reservationId,
        List<RoomServiceItem> items,
        RoomServiceOrderStatus status,
        String deliveryNotes,
        OffsetDateTime requestedAt,
        OffsetDateTime confirmedAt,
        OffsetDateTime deliveredAt,
        OffsetDateTime createdAt
) {}
