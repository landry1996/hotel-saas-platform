package com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository;

import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantDomainJpaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TenantDomainJpaRepository extends JpaRepository<TenantDomainJpaEntity, UUID> {

    @EntityGraph(attributePaths = "tenant")
    Optional<TenantDomainJpaEntity> findByFqdnIgnoreCase(String fqdn);

    @EntityGraph(attributePaths = "tenant")
    Optional<TenantDomainJpaEntity> findByFqdnIgnoreCaseAndVerifiedTrue(String fqdn);

    boolean existsByFqdnIgnoreCase(String fqdn);

    List<TenantDomainJpaEntity> findByTenant_IdOrderByPrimaryDescFqdnAsc(UUID tenantId);

    Optional<TenantDomainJpaEntity> findByIdAndTenant_Id(UUID id, UUID tenantId);

    long countByTenant_Id(UUID tenantId);

    @Modifying
    @Query("UPDATE TenantDomainJpaEntity d SET d.primary = false WHERE d.tenant.id = :tenantId AND d.id <> :excludeId")
    void clearPrimaryExcept(@Param("tenantId") UUID tenantId, @Param("excludeId") UUID excludeId);
}
