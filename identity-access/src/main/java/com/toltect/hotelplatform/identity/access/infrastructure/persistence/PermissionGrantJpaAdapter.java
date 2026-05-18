package com.toltect.hotelplatform.identity.access.infrastructure.persistence;

import com.toltect.hotelplatform.identity.access.domain.model.PermissionAction;
import com.toltect.hotelplatform.identity.access.domain.model.PermissionGrant;
import com.toltect.hotelplatform.identity.access.domain.model.ProtectedModule;
import com.toltect.hotelplatform.identity.access.domain.port.out.LoadPermissionGrantPort;
import com.toltect.hotelplatform.identity.access.domain.port.out.SavePermissionGrantPort;
import com.toltect.hotelplatform.identity.access.infrastructure.persistence.entity.PermissionGrantJpaEntity;
import com.toltect.hotelplatform.identity.access.infrastructure.persistence.repository.PermissionGrantJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
@Transactional
public class PermissionGrantJpaAdapter implements SavePermissionGrantPort, LoadPermissionGrantPort {
    private final PermissionGrantJpaRepository repository;

    public PermissionGrantJpaAdapter(PermissionGrantJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public PermissionGrant save(PermissionGrant grant) {
        PermissionGrantJpaEntity entity = new PermissionGrantJpaEntity();
        entity.setId(grant.id());
        entity.setTenantId(grant.tenantId());
        entity.setUserId(grant.userId());
        entity.setModule(grant.module().name());
        entity.setAction(grant.action().name());
        entity.setScope(grant.scope());
        entity.setGrantedAt(grant.grantedAt());
        entity.setGrantedBy(grant.grantedBy());
        entity.setEnabled(grant.enabled());
        repository.save(entity);
        return grant;
    }

    @Override
    public void disableByBusinessKey(String tenantId, String userId, String module, String action) {
        repository.disableByBusinessKey(tenantId, userId, module, action);
    }

    @Override
    public List<PermissionGrant> saveAll(List<PermissionGrant> grants) {
        return grants.stream().map(this::save).toList();
    }

    @Override
    public List<PermissionGrant> loadActiveByTenantAndUser(UUID tenantId, UUID userId) {
        return repository.findByTenantIdAndUserIdAndEnabledTrue(tenantId, userId).stream().map(entity -> new PermissionGrant(
                entity.getId(), entity.getTenantId(), entity.getUserId(), ProtectedModule.valueOf(entity.getModule()), PermissionAction.valueOf(entity.getAction()),
                entity.getScope(), entity.getGrantedAt(), entity.getGrantedBy(), entity.isEnabled()
        )).toList();
    }
}
