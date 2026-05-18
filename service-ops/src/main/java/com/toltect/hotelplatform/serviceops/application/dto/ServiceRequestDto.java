package com.toltect.hotelplatform.serviceops.application.dto;

import com.toltect.hotelplatform.serviceops.domain.model.ServiceRequestStatus;
import com.toltect.hotelplatform.serviceops.domain.model.ServiceRequestType;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ServiceRequestDto(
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
