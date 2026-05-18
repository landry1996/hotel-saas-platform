package com.toltect.hotelplatform.pricing.application.dto;

import com.toltect.hotelplatform.pricing.domain.model.PricingRuleType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PricingRuleDto(
        UUID id,
        UUID roomTypeId,
        String name,
        PricingRuleType type,
        BigDecimal baseRate,
        BigDecimal modifier,
        LocalDate validFrom,
        LocalDate validTo,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
