package com.toltect.hotelplatform.identity.access.infrastructure.persistence;

import com.toltect.hotelplatform.identity.access.domain.model.UserSession;
import com.toltect.hotelplatform.identity.access.domain.port.out.LoadUserSessionPort;
import com.toltect.hotelplatform.identity.access.domain.port.out.SaveUserSessionPort;
import com.toltect.hotelplatform.identity.access.infrastructure.persistence.entity.UserSessionJpaEntity;
import com.toltect.hotelplatform.identity.access.infrastructure.persistence.repository.UserSessionJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@Transactional
public class UserSessionJpaAdapter implements SaveUserSessionPort, LoadUserSessionPort {
    private final UserSessionJpaRepository repository;

    public UserSessionJpaAdapter(UserSessionJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserSession save(UserSession session) {
        UserSessionJpaEntity entity = new UserSessionJpaEntity();
        entity.setId(session.id());
        entity.setUserId(session.userId());
        entity.setTenantId(session.tenantId());
        entity.setRefreshTokenFamilyId(session.refreshTokenFamilyId());
        entity.setIpAddress(session.ipAddress());
        entity.setUserAgent(session.userAgent());
        entity.setDeviceName(session.deviceName());
        entity.setCreatedAt(session.createdAt());
        entity.setLastSeenAt(session.lastSeenAt());
        entity.setExpiresAt(session.expiresAt());
        entity.setRevoked(session.revoked());
        entity.setRevokedAt(session.revokedAt());
        entity.setRevokeReason(session.revokeReason());
        repository.save(entity);
        return session;
    }

    @Override public void revoke(UUID sessionId, String reason) { repository.revoke(sessionId, reason); }
    @Override public void revokeAll(UUID tenantId, UUID userId, String reason) { repository.revokeAll(tenantId, userId, reason); }
    @Override public Optional<UserSession> findById(UUID sessionId) { return loadById(sessionId); }
    @Override public List<UserSession> findActiveByTenantAndUser(UUID tenantId, UUID userId) { return loadActiveByTenantAndUser(tenantId, userId); }
    @Override public Optional<UserSession> loadById(UUID sessionId) { return repository.findById(sessionId).map(this::toDomain); }
    @Override public List<UserSession> loadActiveByTenantAndUser(UUID tenantId, UUID userId) { return repository.findByTenantIdAndUserIdAndRevokedFalseAndExpiresAtAfter(tenantId, userId, Instant.now()).stream().map(this::toDomain).toList(); }

    private UserSession toDomain(UserSessionJpaEntity e) {
        return new UserSession(e.getId(), e.getUserId(), e.getTenantId(), e.getRefreshTokenFamilyId(), e.getIpAddress(), e.getUserAgent(), e.getDeviceName(), e.getCreatedAt(), e.getLastSeenAt(), e.getExpiresAt(), e.isRevoked(), e.getRevokedAt(), e.getRevokeReason());
    }
}
