package com.toltect.hotelplatform.identity.domain.port.out;

import java.util.List;
import java.util.UUID;

public interface LoadUserTenantRolesPort {

    List<String> loadRoleCodes(UUID userId, String tenantCode);

    /** Returns all PLATFORM_* role codes held by this user across any tenant membership. */
    List<String> loadPlatformRoles(UUID userId);
}
