package com.toltect.hotelplatform.housekeeping.domain.model;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

public record HousekeepingTask(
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
