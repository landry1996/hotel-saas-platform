package com.toltect.hotelplatform.identity.access.infrastructure.persistence;

import com.toltect.hotelplatform.identity.access.domain.model.PermissionAction;
import com.toltect.hotelplatform.identity.access.domain.model.ProtectedModule;
import com.toltect.hotelplatform.identity.access.domain.model.ResourcePermissionGrant;
import com.toltect.hotelplatform.identity.access.domain.port.out.LoadResourcePermissionGrantPort;
import com.toltect.hotelplatform.identity.access.domain.port.out.SaveResourcePermissionGrantPort;
import com.toltect.hotelplatform.identity.access.infrastructure.persistence.entity.ResourcePermissionGrantJpaEntity;
import com.toltect.hotelplatform.identity.access.infrastructure.persistence.repository.ResourcePermissionGrantJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ResourcePermissionGrantJpaAdapter implements LoadResourcePermissionGrantPort, SaveResourcePermissionGrantPort {
    private final ResourcePermissionGrantJpaRepository repository;

    public ResourcePermissionGrantJpaAdapter(ResourcePermissionGrantJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<ResourcePermissionGrant> loadActiveByTenantAndUser(UUID tenantId, UUID userId) {
        return repository.findByTenantIdAndUserIdAndActiveTrue(tenantId, userId).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<ResourcePermissionGrant> loadById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public ResourcePermissionGrant save(ResourcePermissionGrant grant) {
        repository.save(toEntity(grant));
        return grant;
    }

    private ResourcePermissionGrant toDomain(ResourcePermissionGrantJpaEntity entity) {
        return new ResourcePermissionGrant(entity.getId(), entity.getTenantId(), entity.getUserId(), ProtectedModule.valueOf(entity.getModule()), PermissionAction.valueOf(entity.getAction()), entity.getResourceType(), entity.getResourceId(), entity.isActive(), entity.getGrantedAt(), entity.getGrantedBy());
    }

    private ResourcePermissionGrantJpaEntity toEntity(ResourcePermissionGrant grant) {
        ResourcePermissionGrantJpaEntity entity = new ResourcePermissionGrantJpaEntity();
        entity.setId(grant.id()); entity.setTenantId(grant.tenantId()); entity.setUserId(grant.userId());
        entity.setModule(grant.module().name()); entity.setAction(grant.action().name()); entity.setResourceType(grant.resourceType()); entity.setResourceId(grant.resourceId());
        entity.setActive(grant.active()); entity.setGrantedAt(grant.grantedAt()); entity.setGrantedBy(grant.grantedBy());
        return entity;
    }
}
