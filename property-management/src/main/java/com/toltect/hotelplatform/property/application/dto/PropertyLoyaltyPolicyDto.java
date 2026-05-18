package com.toltect.hotelplatform.property.application.dto;

import com.toltect.hotelplatform.property.domain.model.CrossPropertyPolicyType;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PropertyLoyaltyPolicyDto(
        UUID id,
        UUID groupId,
        CrossPropertyPolicyType policyType,
        BigDecimal earnMultiplier,
        BigDecimal redeemMultiplier,
        OffsetDateTime effectiveFrom,
        OffsetDateTime effectiveTo,
        boolean active
) {}
