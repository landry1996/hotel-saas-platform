package com.toltect.hotelplatform.distribution.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ChannelRatePlan(
        UUID id,
        UUID channelId,
        String name,
        UUID roomTypeId,
        BigDecimal rate,
        String currency,
        BigDecimal commissionRate,
        boolean active,
        OffsetDateTime validFrom,
        OffsetDateTime validTo,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
