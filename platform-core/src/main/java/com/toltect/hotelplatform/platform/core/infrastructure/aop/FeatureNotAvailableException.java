package com.toltect.hotelplatform.platform.core.infrastructure.aop;

import com.toltect.hotelplatform.platform.core.domain.model.PlanFeature;

public class FeatureNotAvailableException extends RuntimeException {
    private final PlanFeature feature;

    public FeatureNotAvailableException(PlanFeature feature) {
        super("Feature not available on current plan: " + feature.name());
        this.feature = feature;
    }

    public PlanFeature getFeature() { return feature; }
}
