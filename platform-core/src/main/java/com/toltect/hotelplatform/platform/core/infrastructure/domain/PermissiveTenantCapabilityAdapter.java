package com.toltect.hotelplatform.platform.core.infrastructure.domain;

import com.toltect.hotelplatform.platform.core.domain.port.out.TenantCapabilityPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Default permissive implementation — allows all features.
 * Replace with a subscription-plan-aware adapter when the billing engine is wired.
 */
@Component
public class PermissiveTenantCapabilityAdapter implements TenantCapabilityPort {

    @Override
    public boolean supportsCustomDomain(UUID tenantId) {
        return true;
    }
}
