package com.toltect.hotelplatform.platform.core.application.dto;

import java.time.Instant;
import java.util.UUID;

public record TenantBillingAdminDto(
        UUID tenantId,
        String tenantCode,
        String publicName,
        String subscriptionStatus,
        String planName,
        String currencyCode,
        Instant subscriptionStartedAt,
        Instant subscriptionEndsAt,
        boolean trialActive
) {}
