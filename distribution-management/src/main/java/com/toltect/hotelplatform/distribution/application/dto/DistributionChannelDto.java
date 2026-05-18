package com.toltect.hotelplatform.distribution.application.dto;

import com.toltect.hotelplatform.distribution.domain.model.ChannelType;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DistributionChannelDto(
        UUID id,
        String name,
        ChannelType type,
        String externalCode,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
