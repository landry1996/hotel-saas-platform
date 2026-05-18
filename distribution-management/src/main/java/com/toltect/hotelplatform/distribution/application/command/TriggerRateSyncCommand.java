package com.toltect.hotelplatform.distribution.application.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record TriggerRateSyncCommand(
        @NotNull UUID channelId,
        @NotNull UUID roomTypeId,
        @NotNull LocalDate from,
        @NotNull LocalDate to,
        @NotBlank String currency
) {}
