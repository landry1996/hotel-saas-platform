package com.toltect.hotelplatform.distribution.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record RateParityAlert(
        UUID id,
        UUID channelId,
        UUID roomTypeId,
        LocalDate date,
        BigDecimal channelRate,
        BigDecimal referenceRate,
        String currency,
        BigDecimal deviationPercent,
        OffsetDateTime alertedAt,
        OffsetDateTime createdAt
) {}
