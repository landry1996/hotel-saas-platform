package com.toltect.hotelplatform.identity.access.domain.port.out;

import com.toltect.hotelplatform.identity.access.domain.model.ResourcePermissionGrant;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadResourcePermissionGrantPort {
    List<ResourcePermissionGrant> loadActiveByTenantAndUser(UUID tenantId, UUID userId);
    Optional<ResourcePermissionGrant> loadById(UUID id);
}
