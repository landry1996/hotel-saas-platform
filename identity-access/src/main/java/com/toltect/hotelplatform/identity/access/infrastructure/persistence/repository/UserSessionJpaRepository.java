package com.toltect.hotelplatform.identity.access.infrastructure.persistence.repository;

import com.toltect.hotelplatform.identity.access.infrastructure.persistence.entity.UserSessionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface UserSessionJpaRepository extends JpaRepository<UserSessionJpaEntity, UUID> {
    List<UserSessionJpaEntity> findByTenantIdAndUserIdAndRevokedFalseAndExpiresAtAfter(UUID tenantId, UUID userId, Instant now);

    @Modifying
    @Query("update UserSessionJpaEntity s set s.revoked = true, s.revokedAt = CURRENT_TIMESTAMP, s.revokeReason = :reason where s.id = :sessionId")
    void revoke(UUID sessionId, String reason);

    @Modifying
    @Query("update UserSessionJpaEntity s set s.revoked = true, s.revokedAt = CURRENT_TIMESTAMP, s.revokeReason = :reason where s.tenantId = :tenantId and s.userId = :userId and s.revoked = false")
    void revokeAll(UUID tenantId, UUID userId, String reason);
}
