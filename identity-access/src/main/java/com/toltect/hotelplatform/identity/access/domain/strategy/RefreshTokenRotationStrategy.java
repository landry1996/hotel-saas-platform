package com.toltect.hotelplatform.identity.access.domain.strategy;

import com.toltect.hotelplatform.identity.access.domain.model.RefreshToken;

public interface RefreshTokenRotationStrategy {
    RefreshToken rotate(RefreshToken currentToken, String newTokenHash);
}
