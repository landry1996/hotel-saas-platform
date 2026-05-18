package com.toltect.hotelplatform.platform.core.infrastructure.aop;

import com.toltect.hotelplatform.platform.core.domain.model.PlanFeature;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Guards a method behind a plan feature gate.
 * Throws FeatureNotAvailableException when the current tenant's plan
 * does not include the required feature.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiresFeature {
    PlanFeature value();
}
