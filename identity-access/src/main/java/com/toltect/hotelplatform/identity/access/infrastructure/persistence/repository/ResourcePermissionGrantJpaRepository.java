package com.toltect.hotelplatform.identity.access.infrastructure.persistence.repository;

import com.toltect.hotelplatform.identity.access.infrastructure.persistence.entity.ResourcePermissionGrantJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ResourcePermissionGrantJpaRepository extends JpaRepository<ResourcePermissionGrantJpaEntity, UUID> {
    List<ResourcePermissionGrantJpaEntity> findByTenantIdAndUserIdAndActiveTrue(UUID tenantId, UUID userId);
}
