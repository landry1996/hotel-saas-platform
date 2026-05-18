package com.toltect.hotelplatform.event.application.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record BookEventCommand(
        @NotNull UUID eventId,
        @NotNull UUID guestId,
        @NotNull @Min(1) int seats
) {}
