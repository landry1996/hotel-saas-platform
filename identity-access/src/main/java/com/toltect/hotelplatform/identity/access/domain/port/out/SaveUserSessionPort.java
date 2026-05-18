package com.toltect.hotelplatform.identity.access.domain.port.out;

import com.toltect.hotelplatform.identity.access.domain.model.UserSession;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SaveUserSessionPort {
    UserSession save(UserSession session);
    void revoke(UUID sessionId, String reason);
    void revokeAll(UUID tenantId, UUID userId, String reason);
    Optional<UserSession> findById(UUID sessionId);
    List<UserSession> findActiveByTenantAndUser(UUID tenantId, UUID userId);
}
