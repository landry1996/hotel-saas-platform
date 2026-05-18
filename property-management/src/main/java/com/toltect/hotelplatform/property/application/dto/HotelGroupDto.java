package com.toltect.hotelplatform.property.application.dto;

import com.toltect.hotelplatform.property.domain.model.GroupStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record HotelGroupDto(
        UUID id,
        String code,
        String name,
        String hqCountryCode,
        GroupStatus status,
        OffsetDateTime createdAt
) {}
