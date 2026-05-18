package com.toltect.hotelplatform.identity.access.application.port.in;

import com.toltect.hotelplatform.identity.access.application.command.RevokeAllSessionsCommand;
import com.toltect.hotelplatform.identity.access.application.command.RevokeSessionCommand;
import com.toltect.hotelplatform.identity.access.application.dto.UserSessionDto;

import java.util.List;
import java.util.UUID;

public interface SessionManagementUseCase {
    List<UserSessionDto> listActive(UUID tenantId, UUID userId);
    int countActive(UUID tenantId, UUID userId);
    void revoke(RevokeSessionCommand command);
    void revokeAll(RevokeAllSessionsCommand command);
}
