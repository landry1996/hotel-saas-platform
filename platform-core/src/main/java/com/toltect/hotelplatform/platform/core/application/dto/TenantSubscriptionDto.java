package com.toltect.hotelplatform.platform.core.application.dto;

import com.toltect.hotelplatform.platform.core.domain.model.SubscriptionStatus;
import com.toltect.hotelplatform.platform.core.domain.model.TenantSubscription;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TenantSubscriptionDto(
        UUID id,
        UUID tenantId,
        String plan,
        SubscriptionStatus status,
        OffsetDateTime trialEndsAt,
        OffsetDateTime currentPeriodStart,
        OffsetDateTime currentPeriodEnd
) {
    public static TenantSubscriptionDto from(TenantSubscription s) {
        return new TenantSubscriptionDto(
                s.id(), s.tenantId(), s.plan().name(), s.status(),
                s.trialEndsAt(), s.currentPeriodStart(), s.currentPeriodEnd()
        );
    }
}
