package com.toltect.hotelplatform.housekeeping.domain.model;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

public record MaintenanceRequest(
        UUID id,
        UUID roomId,
        UUID reportedByStaffId,
        MaintenanceType type,
        MaintenancePriority priority,
        MaintenanceStatus status,
        String description,
        UUID assignedTechnicianId,
        LocalDateTime scheduledAt,
        OffsetDateTime resolvedAt,
        String resolution,
        String iotAlertRef,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
