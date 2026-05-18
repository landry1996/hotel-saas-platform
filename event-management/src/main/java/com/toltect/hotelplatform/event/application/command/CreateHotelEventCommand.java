package com.toltect.hotelplatform.event.application.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record CreateHotelEventCommand(
        @NotBlank String name,
        String description,
        @NotBlank String venue,
        @NotNull @Min(1) int maxCapacity,
        @NotNull @Positive BigDecimal pricePerPerson,
        @NotBlank String currency,
        @NotNull OffsetDateTime startAt,
        @NotNull OffsetDateTime endAt
) {}
