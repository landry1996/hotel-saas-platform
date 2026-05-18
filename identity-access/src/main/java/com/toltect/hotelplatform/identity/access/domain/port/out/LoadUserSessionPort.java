package com.toltect.hotelplatform.identity.access.domain.port.out;

import com.toltect.hotelplatform.identity.access.domain.model.UserSession;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadUserSessionPort {
    Optional<UserSession> loadById(UUID sessionId);
    List<UserSession> loadActiveByTenantAndUser(UUID tenantId, UUID userId);
}
