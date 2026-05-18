package com.toltect.hotelplatform.platform.core.domain.port.out;

import java.util.UUID;

public interface TenantCapabilityPort {

    boolean supportsCustomDomain(UUID tenantId);
}
