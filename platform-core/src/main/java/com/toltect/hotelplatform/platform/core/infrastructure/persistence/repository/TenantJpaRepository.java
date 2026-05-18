package com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository;

import com.toltect.hotelplatform.platform.core.domain.model.TenantStatus;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantJpaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TenantJpaRepository extends JpaRepository<TenantJpaEntity, UUID> {

    Optional<TenantJpaEntity> findByCode(String code);

    boolean existsByCode(String code);

    boolean existsBySchemaName(String schemaName);

    @EntityGraph(attributePaths = {"domains", "branding"})
    Optional<TenantJpaEntity> findWithDomainsByCode(String code);

    long countByStatus(TenantStatus status);
}
