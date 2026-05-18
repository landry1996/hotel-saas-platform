package com.toltect.hotelplatform.platform.core.application.dto;

import com.toltect.hotelplatform.platform.core.domain.model.Gender;
import com.toltect.hotelplatform.platform.core.domain.model.IdentityDocumentType;
import com.toltect.hotelplatform.platform.core.domain.model.UserStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record PlatformUserProfileDto(
        UUID id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        IdentityDocumentType identityDocumentType,
        String identityDocumentNumber,
        String nationalityCode,
        Gender gender,
        String professionalActivity,
        UserStatus status,
        boolean mfaEnabled,
        OffsetDateTime emailVerifiedAt,
        OffsetDateTime phoneVerifiedAt,
        OffsetDateTime lastLoginAt
) {}
