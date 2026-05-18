package com.toltect.hotelplatform.restaurant.application.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateDiningTableCommand(
        @NotBlank String tableNumber,
        @NotNull @Min(1) int capacity,
        String location
) {}
