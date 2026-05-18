package com.toltect.hotelplatform.booking.application.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateReservationCommand(
        @NotNull UUID guestId,
        @NotNull UUID roomId,
        @NotNull LocalDate dateArriveePrevue,
        @NotNull LocalDate dateDepartPrevue,
        @Min(1) int nombreAdultes,
        @Min(0) int nombreEnfants,
        BigDecimal montantTotal,
        String devise
) {}
