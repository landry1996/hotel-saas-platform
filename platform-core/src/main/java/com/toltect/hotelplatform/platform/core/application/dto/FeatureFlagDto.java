package com.toltect.hotelplatform.platform.core.application.dto;

import com.toltect.hotelplatform.platform.core.domain.model.FeatureFlagOverride;

import java.util.UUID;

public record FeatureFlagDto(
        UUID id,
        UUID tenantId,
        String feature,
        boolean enabled,
        String overrideReason
) {
    public static FeatureFlagDto from(FeatureFlagOverride o) {
        return new FeatureFlagDto(o.id(), o.tenantId(), o.feature().name(), o.enabled(), o.overrideReason());
    }
}
