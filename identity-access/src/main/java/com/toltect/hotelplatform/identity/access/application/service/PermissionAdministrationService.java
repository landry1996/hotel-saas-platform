package com.toltect.hotelplatform.identity.access.application.service;

import com.toltect.hotelplatform.identity.access.application.command.BulkGrantPermissionCommand;
import com.toltect.hotelplatform.identity.access.application.command.GrantPermissionCommand;
import com.toltect.hotelplatform.identity.access.application.command.RevokePermissionCommand;
import com.toltect.hotelplatform.identity.access.application.dto.PermissionGrantDto;
import com.toltect.hotelplatform.identity.access.application.port.in.PermissionAdministrationUseCase;
import com.toltect.hotelplatform.identity.access.domain.model.PermissionGrant;
import com.toltect.hotelplatform.identity.access.domain.port.out.LoadPermissionGrantPort;
import com.toltect.hotelplatform.identity.access.domain.port.out.SavePermissionGrantPort;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class PermissionAdministrationService implements PermissionAdministrationUseCase {

    private final SavePermissionGrantPort savePermissionGrantPort;
    private final LoadPermissionGrantPort loadPermissionGrantPort;

    public PermissionAdministrationService(SavePermissionGrantPort savePermissionGrantPort, LoadPermissionGrantPort loadPermissionGrantPort) {
        this.savePermissionGrantPort = savePermissionGrantPort;
        this.loadPermissionGrantPort = loadPermissionGrantPort;
    }

    @Override
    public PermissionGrantDto grant(GrantPermissionCommand command) {
        PermissionGrant saved = savePermissionGrantPort.save(new PermissionGrant(
                UUID.randomUUID(), command.tenantId(), command.userId(), command.module(), command.action(),
                command.scope(), Instant.now(), command.grantedBy(), true));
        return toDto(saved);
    }

    @Override
    public List<PermissionGrantDto> grantAll(BulkGrantPermissionCommand command) {
        Instant now = Instant.now();
        List<PermissionGrant> grants = command.grants().stream()
                .map(g -> new PermissionGrant(UUID.randomUUID(), g.tenantId(), g.userId(), g.module(), g.action(), g.scope(), now, g.grantedBy(), true))
                .toList();
        return savePermissionGrantPort.saveAll(grants).stream().map(this::toDto).toList();
    }

    @Override
    public void revoke(RevokePermissionCommand command) {
        savePermissionGrantPort.disableByBusinessKey(command.tenantId().toString(), command.userId().toString(), command.module().name(), command.action().name());
    }

    @Override
    public List<PermissionGrantDto> list(UUID tenantId, UUID userId) {
        return loadPermissionGrantPort.loadActiveByTenantAndUser(tenantId, userId).stream().map(this::toDto).toList();
    }

    private PermissionGrantDto toDto(PermissionGrant grant) {
        return new PermissionGrantDto(grant.id(), grant.tenantId(), grant.userId(), grant.module(), grant.action(), grant.scope(), grant.grantedAt(), grant.grantedBy(), grant.enabled());
    }
}
