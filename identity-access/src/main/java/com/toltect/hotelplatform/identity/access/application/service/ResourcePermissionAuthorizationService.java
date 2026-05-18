package com.toltect.hotelplatform.identity.access.application.service;

import com.toltect.hotelplatform.identity.access.domain.model.PermissionAction;
import com.toltect.hotelplatform.identity.access.domain.model.ProtectedModule;
import com.toltect.hotelplatform.identity.access.domain.port.out.LoadResourcePermissionGrantPort;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ResourcePermissionAuthorizationService {
    private final LoadResourcePermissionGrantPort loadPort;

    public ResourcePermissionAuthorizationService(LoadResourcePermissionGrantPort loadPort) {
        this.loadPort = loadPort;
    }

    public boolean isGranted(UUID tenantId, UUID userId, ProtectedModule module, PermissionAction action, String resourceType, String resourceId) {
        return loadPort.loadActiveByTenantAndUser(tenantId, userId).stream().anyMatch(grant ->
                grant.module() == module && grant.action() == action &&
                        resourceType.equalsIgnoreCase(grant.resourceType()) && resourceId.equalsIgnoreCase(grant.resourceId()));
    }
}
