package com.toltect.hotelplatform.platform.core.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TenantSubscription(
        UUID id,
        UUID tenantId,
        SaasPlan plan,
        SubscriptionStatus status,
        OffsetDateTime trialEndsAt,
        OffsetDateTime currentPeriodStart,
        OffsetDateTime currentPeriodEnd,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public boolean isActive() {
        return status == SubscriptionStatus.ACTIVE || status == SubscriptionStatus.TRIAL;
    }
}
