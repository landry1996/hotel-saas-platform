package com.toltect.hotelplatform.inventory.application.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateRoomCommand(
        @NotNull UUID roomTypeId,
        @NotBlank @Size(max = 20) String numeroChambre,
        Integer etage,
        @Size(max = 50) String aile
) {}
