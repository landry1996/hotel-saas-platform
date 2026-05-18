package com.toltect.hotelplatform.housekeeping.application.command;

import com.toltect.hotelplatform.housekeeping.domain.model.TaskPriority;
import com.toltect.hotelplatform.housekeeping.domain.model.TaskType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateHousekeepingTaskCommand(
        @NotNull UUID roomId,
        @NotNull TaskType type,
        @NotNull TaskPriority priority,
        LocalDateTime scheduledAt,
        String notes
) {}
