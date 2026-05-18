package com.toltect.hotelplatform.housekeeping.application.dto;

import com.toltect.hotelplatform.housekeeping.domain.model.InspectionStatus;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record InspectionChecklistDto(
        UUID id,
        UUID taskId,
        UUID inspectorId,
        List<ChecklistItemDto> items,
        InspectionStatus status,
        OffsetDateTime completedAt,
        String remarks,
        OffsetDateTime createdAt
) {}
