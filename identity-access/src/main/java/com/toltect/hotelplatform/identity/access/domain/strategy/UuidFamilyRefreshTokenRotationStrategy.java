package com.toltect.hotelplatform.identity.access.domain.strategy;

import com.toltect.hotelplatform.identity.access.domain.model.RefreshToken;
import com.toltect.hotelplatform.identity.access.domain.model.RefreshTokenStatus;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public class UuidFamilyRefreshTokenRotationStrategy implements RefreshTokenRotationStrategy {

    @Override
    public RefreshToken rotate(RefreshToken currentToken, String newTokenHash) {
        return new RefreshToken(
                UUID.randomUUID(),
                currentToken.userId(),
                currentToken.tenantId(),
                newTokenHash,
                currentToken.familyId() == null ? UUID.randomUUID().toString() : currentToken.familyId(),
                currentToken.id().toString(),
                RefreshTokenStatus.ACTIVE,
                Instant.now(),
                Instant.now().plus(30, ChronoUnit.DAYS),
                null,
                null
        );
    }
}
