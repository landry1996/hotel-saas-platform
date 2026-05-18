package com.toltect.hotelplatform.housekeeping.application.dto;

import com.toltect.hotelplatform.housekeeping.domain.model.TaskPriority;
import com.toltect.hotelplatform.housekeeping.domain.model.TaskStatus;
import com.toltect.hotelplatform.housekeeping.domain.model.TaskType;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

public record HousekeepingTaskDto(
        UUID id,
        UUID roomId,
        TaskType type,
        TaskPriority priority,
        TaskStatus status,
        UUID assignedStaffId,
        LocalDateTime scheduledAt,
        OffsetDateTime startedAt,
        OffsetDateTime completedAt,
        String notes,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
