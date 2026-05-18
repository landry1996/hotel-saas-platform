package com.toltect.hotelplatform.identity.access.application.service;

import com.toltect.hotelplatform.identity.access.application.command.GrantResourcePermissionCommand;
import com.toltect.hotelplatform.identity.access.application.command.RevokeResourcePermissionCommand;
import com.toltect.hotelplatform.identity.access.application.dto.ResourcePermissionGrantDto;
import com.toltect.hotelplatform.identity.access.domain.model.ResourcePermissionGrant;
import com.toltect.hotelplatform.identity.access.domain.port.out.LoadResourcePermissionGrantPort;
import com.toltect.hotelplatform.identity.access.domain.port.out.SaveResourcePermissionGrantPort;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ResourcePermissionAdministrationService {
    private final SaveResourcePermissionGrantPort savePort;
    private final LoadResourcePermissionGrantPort loadPort;

    public ResourcePermissionAdministrationService(SaveResourcePermissionGrantPort savePort, LoadResourcePermissionGrantPort loadPort) {
        this.savePort = savePort;
        this.loadPort = loadPort;
    }

    public ResourcePermissionGrantDto grant(GrantResourcePermissionCommand command) {
        ResourcePermissionGrant grant = new ResourcePermissionGrant(
                UUID.randomUUID(), command.tenantId(), command.userId(), command.module(), command.action(),
                command.resourceType(), command.resourceId(), true, Instant.now(), command.grantedBy());
        return toDto(savePort.save(grant));
    }

    public void revoke(RevokeResourcePermissionCommand command) {
        ResourcePermissionGrant current = loadPort.loadById(command.grantId())
                .orElseThrow(() -> new NotFoundException("Resource permission grant not found"));
        savePort.save(new ResourcePermissionGrant(
                current.id(), current.tenantId(), current.userId(), current.module(), current.action(),
                current.resourceType(), current.resourceId(), false, current.grantedAt(), current.grantedBy()));
    }

    public List<ResourcePermissionGrantDto> list(UUID tenantId, UUID userId) {
        return loadPort.loadActiveByTenantAndUser(tenantId, userId).stream().map(this::toDto).toList();
    }

    private ResourcePermissionGrantDto toDto(ResourcePermissionGrant grant) {
        return new ResourcePermissionGrantDto(grant.id(), grant.tenantId(), grant.userId(), grant.module(), grant.action(), grant.resourceType(), grant.resourceId(), grant.active(), grant.grantedAt(), grant.grantedBy());
    }
}
