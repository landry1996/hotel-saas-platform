package com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository;

import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessStatus;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.SupportAccessRequestJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.time.OffsetDateTime;

public interface SupportAccessRequestJpaRepository extends JpaRepository<SupportAccessRequestJpaEntity, UUID> {

    List<SupportAccessRequestJpaEntity> findByRequesterUserId(UUID requesterUserId);

    List<SupportAccessRequestJpaEntity> findByTenant_Id(UUID tenantId);

    List<SupportAccessRequestJpaEntity> findByStatus(SupportAccessStatus status);

    @Query("""
            SELECT r FROM SupportAccessRequestJpaEntity r
            WHERE r.requesterUserId = :uid
              AND r.tenant.id = :tenantId
              AND r.status = 'APPROVED'
              AND (r.expiresAt IS NULL OR r.expiresAt > CURRENT_TIMESTAMP)
            ORDER BY r.createdAt DESC
            """)
    Optional<SupportAccessRequestJpaEntity> findActiveByRequesterAndTenant(
            @Param("uid") UUID requesterUserId,
            @Param("tenantId") UUID tenantId);

    long countByStatus(SupportAccessStatus status);

    @Query("""
            SELECT COUNT(r) FROM SupportAccessRequestJpaEntity r
            WHERE r.status = 'APPROVED'
              AND (r.expiresAt IS NULL OR r.expiresAt > CURRENT_TIMESTAMP)
            """)
    long countActiveNonExpired();
}
