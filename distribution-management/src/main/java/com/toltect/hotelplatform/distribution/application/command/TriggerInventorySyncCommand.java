package com.toltect.hotelplatform.distribution.application.command;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record TriggerInventorySyncCommand(
        @NotNull UUID channelId,
        @NotNull LocalDate from,
        @NotNull LocalDate to
) {}
