package com.toltect.hotelplatform.revenue.application.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record RequestPriceRecommendationCommand(
        @NotNull UUID roomTypeId,
        @NotNull LocalDate targetDate,
        @NotBlank String currency
) {}
