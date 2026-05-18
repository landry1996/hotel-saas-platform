package com.toltect.hotelplatform.inventory.application.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateRoomTypeCommand(
        @NotBlank @Size(max = 50) String codeType,
        @NotBlank @Size(max = 120) String libelleType,
        @Min(1) int capaciteAdultes,
        @Min(0) int capaciteEnfants,
        @NotNull BigDecimal prixBase,
        @NotBlank @Size(min = 3, max = 3) String deviseBase
) {}
