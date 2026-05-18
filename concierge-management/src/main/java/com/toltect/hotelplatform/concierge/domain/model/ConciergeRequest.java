package com.toltect.hotelplatform.concierge.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ConciergeRequest(
        UUID id,
        UUID guestId,
        ConciergeRequestType type,
        ConciergeRequestStatus status,
        String details,
        UUID assignedStaffId,
        String resolution,
        OffsetDateTime requestedAt,
        OffsetDateTime completedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
