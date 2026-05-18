package com.toltect.hotelplatform.platform.core.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record FeatureFlagOverride(
        UUID id,
        UUID tenantId,
        PlanFeature feature,
        boolean enabled,
        String overrideReason,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
