package com.toltect.hotelplatform.revenue.application.command;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record GenerateForecastCommand(
        @NotNull UUID roomTypeId,
        @NotNull LocalDate from,
        @NotNull LocalDate to
) {}
