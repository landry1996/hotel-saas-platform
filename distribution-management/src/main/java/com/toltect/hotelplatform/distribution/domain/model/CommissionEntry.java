package com.toltect.hotelplatform.distribution.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CommissionEntry(
        UUID id,
        UUID channelId,
        String externalRef,
        BigDecimal baseAmount,
        BigDecimal commissionRate,
        BigDecimal commissionAmount,
        String currency,
        String billingPeriod,
        CommissionStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
