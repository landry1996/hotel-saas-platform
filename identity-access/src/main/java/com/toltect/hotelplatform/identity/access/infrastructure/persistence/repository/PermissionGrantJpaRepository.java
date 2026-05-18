package com.toltect.hotelplatform.identity.access.infrastructure.persistence.repository;

import com.toltect.hotelplatform.identity.access.infrastructure.persistence.entity.PermissionGrantJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface PermissionGrantJpaRepository extends JpaRepository<PermissionGrantJpaEntity, UUID> {
    List<PermissionGrantJpaEntity> findByTenantIdAndUserIdAndEnabledTrue(UUID tenantId, UUID userId);

    @Modifying
    @Query("update PermissionGrantJpaEntity p set p.enabled = false where cast(p.tenantId as string) = :tenantId and cast(p.userId as string) = :userId and p.module = :module and p.action = :action")
    void disableByBusinessKey(String tenantId, String userId, String module, String action);
}
