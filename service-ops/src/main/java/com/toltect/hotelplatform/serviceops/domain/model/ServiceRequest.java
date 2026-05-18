package com.toltect.hotelplatform.serviceops.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ServiceRequest(
        UUID id,
        UUID guestId,
        String roomNumber,
        ServiceRequestType type,
        ServiceRequestStatus status,
        String notes,
        UUID assignedStaffId,
        OffsetDateTime requestedAt,
        OffsetDateTime resolvedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
