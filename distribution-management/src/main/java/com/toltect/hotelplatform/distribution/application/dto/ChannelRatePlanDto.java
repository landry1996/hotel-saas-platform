package com.toltect.hotelplatform.distribution.application.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ChannelRatePlanDto(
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
