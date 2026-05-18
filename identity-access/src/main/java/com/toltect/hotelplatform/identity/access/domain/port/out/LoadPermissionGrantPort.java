package com.toltect.hotelplatform.identity.access.domain.port.out;

import com.toltect.hotelplatform.identity.access.domain.model.PermissionGrant;

import java.util.List;
import java.util.UUID;

public interface LoadPermissionGrantPort {
    List<PermissionGrant> loadActiveByTenantAndUser(UUID tenantId, UUID userId);
}
