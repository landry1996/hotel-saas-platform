package com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository;

import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantMembershipJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TenantMembershipJpaRepository extends JpaRepository<TenantMembershipJpaEntity, UUID> {

    List<TenantMembershipJpaEntity> findByTenant_Id(UUID tenantId);

    List<TenantMembershipJpaEntity> findByPlatformUser_Id(UUID platformUserId);

    List<TenantMembershipJpaEntity> findByPlatformUser_IdAndTenant_CodeIgnoreCase(UUID platformUserId, String tenantCode);

    boolean existsByTenant_IdAndPlatformUser_Id(UUID tenantId, UUID platformUserId);
}
