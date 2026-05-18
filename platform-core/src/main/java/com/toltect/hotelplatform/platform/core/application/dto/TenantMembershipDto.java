package com.toltect.hotelplatform.platform.core.application.dto;

import com.toltect.hotelplatform.platform.core.domain.model.UserStatus;

import java.util.UUID;

public record TenantMembershipDto(
        UUID id,
        UUID platformUserId,
        String userFirstName,
        String userLastName,
        String userEmail,
        String roleCode,
        boolean owner,
        boolean defaultMembership,
        UserStatus status
) {
}
