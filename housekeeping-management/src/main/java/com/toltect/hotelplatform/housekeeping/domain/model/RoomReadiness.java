package com.toltect.hotelplatform.housekeeping.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record RoomReadiness(
        UUID roomId,
        ReadinessStatus status,
        UUID lastTaskId,
        UUID lastInspectionId,
        String blockedReason,
        OffsetDateTime updatedAt
) {}
