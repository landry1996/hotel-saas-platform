package com.toltect.hotelplatform.identity.access.domain.port.out;

import com.toltect.hotelplatform.identity.access.domain.model.RefreshToken;

public interface SaveRefreshTokenPort {
    RefreshToken save(RefreshToken refreshToken);
}
