package com.toltect.hotelplatform.distribution.application.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CreateChannelRatePlanCommand(
        @NotNull UUID channelId,
        @NotBlank String name,
        @NotNull UUID roomTypeId,
        @NotNull @Positive BigDecimal rate,
        @NotBlank String currency,
        @NotNull @PositiveOrZero BigDecimal commissionRate,
        @NotNull OffsetDateTime validFrom,
        @NotNull OffsetDateTime validTo
) {}
