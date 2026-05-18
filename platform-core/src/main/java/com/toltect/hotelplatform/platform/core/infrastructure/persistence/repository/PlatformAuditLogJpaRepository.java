package com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository;

import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.PlatformAuditLogJpaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface PlatformAuditLogJpaRepository extends JpaRepository<PlatformAuditLogJpaEntity, UUID> {

    List<PlatformAuditLogJpaEntity> findByActorUserIdOrderByOccurredAtDesc(UUID actorUserId, Pageable pageable);

    List<PlatformAuditLogJpaEntity> findByTargetTenantIdOrderByOccurredAtDesc(UUID targetTenantId, Pageable pageable);

    List<PlatformAuditLogJpaEntity> findByEventTypeOrderByOccurredAtDesc(String eventType, Pageable pageable);

    List<PlatformAuditLogJpaEntity> findAllByOrderByOccurredAtDesc(Pageable pageable);

    long countByOccurredAtBetween(OffsetDateTime from, OffsetDateTime to);

    @Query("""
            SELECT COUNT(a) FROM PlatformAuditLogJpaEntity a
            WHERE a.occurredAt BETWEEN :from AND :to
              AND (a.eventType LIKE '%DENIED%'
                OR a.eventType LIKE '%REJECTED%'
                OR a.eventType LIKE '%UNAUTHORIZED%'
                OR a.eventType LIKE '%REVOKED%')
            """)
    long countSuspiciousEventsBetween(
            @Param("from") OffsetDateTime from,
            @Param("to") OffsetDateTime to);

    @Query("""
            SELECT a FROM PlatformAuditLogJpaEntity a
            WHERE a.occurredAt BETWEEN :from AND :to
              AND (a.eventType LIKE '%DENIED%'
                OR a.eventType LIKE '%REJECTED%'
                OR a.eventType LIKE '%UNAUTHORIZED%'
                OR a.eventType LIKE '%REVOKED%')
            ORDER BY a.occurredAt DESC
            """)
    List<PlatformAuditLogJpaEntity> findSuspiciousBetween(
            @Param("from") OffsetDateTime from,
            @Param("to") OffsetDateTime to,
            Pageable pageable);

    @Query("""
            SELECT a FROM PlatformAuditLogJpaEntity a
            WHERE a.occurredAt BETWEEN :from AND :to
            ORDER BY a.occurredAt DESC
            """)
    List<PlatformAuditLogJpaEntity> findBetween(
            @Param("from") OffsetDateTime from,
            @Param("to") OffsetDateTime to,
            Pageable pageable);
}
