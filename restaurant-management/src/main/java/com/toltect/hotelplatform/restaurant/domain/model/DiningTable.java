package com.toltect.hotelplatform.restaurant.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DiningTable(
        UUID id,
        String tableNumber,
        int capacity,
        TableStatus status,
        String location,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
