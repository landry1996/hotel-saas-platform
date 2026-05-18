package com.toltect.hotelplatform.identity.access.domain.model;

public enum RefreshTokenStatus {
    ACTIVE,
    ROTATED,
    REVOKED,
    EXPIRED
}
