package com.toltect.hotelplatform.identity.access.application.service;

import com.toltect.hotelplatform.identity.access.application.command.RevokeAllSessionsCommand;
import com.toltect.hotelplatform.identity.access.application.command.RevokeSessionCommand;
import com.toltect.hotelplatform.identity.access.application.dto.UserSessionDto;
import com.toltect.hotelplatform.identity.access.application.port.in.SessionManagementUseCase;
import com.toltect.hotelplatform.identity.access.domain.model.UserSession;
import com.toltect.hotelplatform.identity.access.domain.port.out.LoadUserSessionPort;
import com.toltect.hotelplatform.identity.access.domain.port.out.SaveUserSessionPort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class SessionManagementService implements SessionManagementUseCase {
    private final LoadUserSessionPort loadUserSessionPort;
    private final SaveUserSessionPort saveUserSessionPort;

    public SessionManagementService(LoadUserSessionPort loadUserSessionPort, SaveUserSessionPort saveUserSessionPort) {
        this.loadUserSessionPort = loadUserSessionPort;
        this.saveUserSessionPort = saveUserSessionPort;
    }

    @Override
    public List<UserSessionDto> listActive(UUID tenantId, UUID userId) {
        return loadUserSessionPort.loadActiveByTenantAndUser(tenantId, userId).stream().map(this::toDto).toList();
    }

    @Override
    public int countActive(UUID tenantId, UUID userId) {
        return saveUserSessionPort.findActiveByTenantAndUser(tenantId, userId).size();
    }

    @Override
    public void revoke(RevokeSessionCommand command) {
        saveUserSessionPort.revoke(command.sessionId(), command.reason());
    }

    @Override
    public void revokeAll(RevokeAllSessionsCommand command) {
        saveUserSessionPort.revokeAll(command.tenantId(), command.userId(), command.reason());
    }

    private UserSessionDto toDto(UserSession session) {
        return new UserSessionDto(session.id(), session.userId(), session.tenantId(), session.deviceName(), session.ipAddress(), session.userAgent(), session.createdAt(), session.lastSeenAt(), session.expiresAt(), session.revoked());
    }
}
