package com.toltect.hotelplatform.distribution.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DistributionChannel(
        UUID id,
        String name,
        ChannelType type,
        String externalCode,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
