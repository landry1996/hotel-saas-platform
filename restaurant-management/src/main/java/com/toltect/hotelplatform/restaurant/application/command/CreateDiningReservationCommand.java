package com.toltect.hotelplatform.restaurant.application.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CreateDiningReservationCommand(
        @NotNull UUID tableId,
        @NotNull UUID guestId,
        @NotNull @Min(1) int partySize,
        @NotNull OffsetDateTime reservedAt,
        String specialRequests
) {}
