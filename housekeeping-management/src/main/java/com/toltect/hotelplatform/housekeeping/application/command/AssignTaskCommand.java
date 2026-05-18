package com.toltect.hotelplatform.housekeeping.application.command;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AssignTaskCommand(
        @NotNull UUID taskId,
        @NotNull UUID staffId
) {}
