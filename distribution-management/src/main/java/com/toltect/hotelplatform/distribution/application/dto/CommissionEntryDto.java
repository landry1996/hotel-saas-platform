package com.toltect.hotelplatform.distribution.application.dto;

import com.toltect.hotelplatform.distribution.domain.model.CommissionStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CommissionEntryDto(
        UUID id,
        UUID channelId,
        String externalRef,
        BigDecimal baseAmount,
        BigDecimal commissionRate,
        BigDecimal commissionAmount,
        String currency,
        String billingPeriod,
        CommissionStatus status,
        OffsetDateTime createdAt
) {}
