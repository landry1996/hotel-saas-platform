package com.toltect.hotelplatform.staff.application.dto;

import com.toltect.hotelplatform.staff.domain.model.StaffRole;
import com.toltect.hotelplatform.staff.domain.model.StaffStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record StaffMemberDto(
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
