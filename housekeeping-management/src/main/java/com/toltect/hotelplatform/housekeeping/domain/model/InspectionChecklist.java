package com.toltect.hotelplatform.housekeeping.domain.model;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record InspectionChecklist(
        UUID id,
        UUID taskId,
        UUID inspectorId,
        List<ChecklistItem> items,
        InspectionStatus status,
        OffsetDateTime completedAt,
        String remarks,
        OffsetDateTime createdAt
) {}
