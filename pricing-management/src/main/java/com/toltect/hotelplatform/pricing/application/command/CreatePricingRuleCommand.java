package com.toltect.hotelplatform.pricing.application.command;

import com.toltect.hotelplatform.pricing.domain.model.PricingRuleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreatePricingRuleCommand(
        @NotNull UUID roomTypeId,
        @NotBlank String name,
        @NotNull PricingRuleType type,
        @NotNull @Positive BigDecimal baseRate,
        BigDecimal modifier,
        @NotNull LocalDate validFrom,
        @NotNull LocalDate validTo
) {}
