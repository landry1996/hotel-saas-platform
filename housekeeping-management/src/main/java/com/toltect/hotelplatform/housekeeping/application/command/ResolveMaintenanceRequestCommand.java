package com.toltect.hotelplatform.housekeeping.application.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ResolveMaintenanceRequestCommand(
        @NotNull UUID requestId,
        @NotBlank String resolution,
        boolean markRoomAvailable
) {}
