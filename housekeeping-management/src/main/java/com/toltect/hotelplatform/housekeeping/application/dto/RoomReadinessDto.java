package com.toltect.hotelplatform.housekeeping.application.dto;

import com.toltect.hotelplatform.housekeeping.domain.model.ReadinessStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record RoomReadinessDto(
        UUID roomId,
        ReadinessStatus status,
        UUID lastTaskId,
        UUID lastInspectionId,
        String blockedReason,
        OffsetDateTime updatedAt
) {}
