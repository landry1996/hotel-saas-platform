package com.toltect.hotelplatform.restaurant.application.dto;

import com.toltect.hotelplatform.restaurant.domain.model.TableStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DiningTableDto(
        UUID id,
        String tableNumber,
        int capacity,
        TableStatus status,
        String location,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
