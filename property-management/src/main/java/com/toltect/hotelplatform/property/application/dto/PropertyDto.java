package com.toltect.hotelplatform.property.application.dto;

import com.toltect.hotelplatform.property.domain.model.PropertyStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record PropertyDto(
        UUID id,
        UUID groupId,
        UUID tenantId,
        String propertyCode,
        String name,
        String countryCode,
        String city,
        int starRating,
        String timezone,
        PropertyStatus status,
        OffsetDateTime createdAt
) {}
