package com.toltect.hotelplatform.identity.domain.model;

import com.toltect.hotelplatform.platform.core.domain.model.UserStatus;

import java.util.UUID;

public record PlatformUserAccount(
        UUID id,
        String email,
        String passwordHash,
        UserStatus status
) {
}
