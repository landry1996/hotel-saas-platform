package com.toltect.hotelplatform.property.application.dto;

import com.toltect.hotelplatform.property.domain.model.OutletStatus;
import com.toltect.hotelplatform.property.domain.model.OutletType;

import java.time.OffsetDateTime;
import java.util.UUID;

public record OutletDto(
        UUID id,
        UUID propertyId,
        String name,
        OutletType type,
        Integer capacity,
        OutletStatus status,
        OffsetDateTime createdAt
) {}
