package com.toltect.hotelplatform.concierge.application.dto;

import com.toltect.hotelplatform.concierge.domain.model.ConciergeRequestStatus;
import com.toltect.hotelplatform.concierge.domain.model.ConciergeRequestType;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ConciergeRequestDto(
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
