package com.toltect.hotelplatform.housekeeping.application.command;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CompleteTaskCommand(
        @NotNull UUID taskId,
        String completionNotes
) {}
