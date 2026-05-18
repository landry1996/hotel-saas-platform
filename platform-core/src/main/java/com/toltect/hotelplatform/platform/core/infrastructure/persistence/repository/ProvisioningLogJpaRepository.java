package com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository;

import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.ProvisioningLogJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProvisioningLogJpaRepository extends JpaRepository<ProvisioningLogJpaEntity, UUID> {

    List<ProvisioningLogJpaEntity> findByTenant_IdOrderByExecutedAtDesc(UUID tenantId);
}
