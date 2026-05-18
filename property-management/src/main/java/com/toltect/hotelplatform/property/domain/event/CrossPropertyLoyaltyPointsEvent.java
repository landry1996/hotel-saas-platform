package com.toltect.hotelplatform.property.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

public record CrossPropertyLoyaltyPointsEvent(
        UUID groupId,
        UUID sourcePropertyId,
        UUID guestId,
        String sourceTenantCode,
        int pointsDelta,
        BigDecimal earnMultiplier,
        String referenceId
) {}
