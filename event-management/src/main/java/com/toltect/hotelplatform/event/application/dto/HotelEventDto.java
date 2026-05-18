package com.toltect.hotelplatform.event.application.dto;

import com.toltect.hotelplatform.event.domain.model.HotelEventStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record HotelEventDto(
        UUID id,
        String name,
        String description,
        String venue,
        int maxCapacity,
        BigDecimal pricePerPerson,
        String currency,
        HotelEventStatus status,
        OffsetDateTime startAt,
        OffsetDateTime endAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
