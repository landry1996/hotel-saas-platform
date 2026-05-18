package com.toltect.hotelplatform.property.infrastructure.persistence.repository;

import com.toltect.hotelplatform.property.infrastructure.persistence.entity.PropertyJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PropertyJpaRepository extends JpaRepository<PropertyJpaEntity, UUID> {
    Optional<PropertyJpaEntity> findByTenantId(UUID tenantId);
    List<PropertyJpaEntity> findByGroupId(UUID groupId);
}
