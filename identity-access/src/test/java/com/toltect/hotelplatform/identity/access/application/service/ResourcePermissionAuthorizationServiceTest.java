package com.toltect.hotelplatform.identity.access.application.service;

import com.toltect.hotelplatform.identity.access.domain.model.PermissionAction;
import com.toltect.hotelplatform.identity.access.domain.model.ProtectedModule;
import com.toltect.hotelplatform.identity.access.domain.model.ResourcePermissionGrant;
import com.toltect.hotelplatform.identity.access.domain.port.out.LoadResourcePermissionGrantPort;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResourcePermissionAuthorizationServiceTest {

    @Test
    void shouldAuthorizeWhenMatchingResourceGrantExists() {
        UUID tenantId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        LoadResourcePermissionGrantPort port = new LoadResourcePermissionGrantPort() {
            @Override public List<ResourcePermissionGrant> loadActiveByTenantAndUser(UUID tenantIdArg, UUID userIdArg) {
                return List.of(new ResourcePermissionGrant(UUID.randomUUID(), tenantId, userId, ProtectedModule.FINANCE, PermissionAction.APPROVE, "ACCOUNTING_PERIOD", "2026-04", true, Instant.now(), UUID.randomUUID()));
            }
            @Override public Optional<ResourcePermissionGrant> loadById(UUID id) { return Optional.empty(); }
        };
        var service = new ResourcePermissionAuthorizationService(port);
        assertTrue(service.isGranted(tenantId, userId, ProtectedModule.FINANCE, PermissionAction.APPROVE, "ACCOUNTING_PERIOD", "2026-04"));
        assertFalse(service.isGranted(tenantId, userId, ProtectedModule.FINANCE, PermissionAction.APPROVE, "ACCOUNTING_PERIOD", "2026-05"));
    }
}
