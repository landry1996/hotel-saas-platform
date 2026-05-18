package com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository;

import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantSubscriptionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TenantSubscriptionJpaRepository extends JpaRepository<TenantSubscriptionJpaEntity, UUID> {
    Optional<TenantSubscriptionJpaEntity> findByTenantId(UUID tenantId);
}
