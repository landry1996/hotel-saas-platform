package com.toltect.hotelplatform.finance.application.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record OpenAccountingPeriodCommand(
        @NotBlank String code,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate
) {}
