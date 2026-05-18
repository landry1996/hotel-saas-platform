package com.toltect.hotelplatform.staff.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record StaffMember(
        UUID id,
        String firstName,
        String lastName,
        String email,
        String phone,
        StaffRole role,
        StaffStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
