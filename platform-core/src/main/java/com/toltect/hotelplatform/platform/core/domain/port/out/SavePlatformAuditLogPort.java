package com.toltect.hotelplatform.platform.core.domain.port.out;

import java.util.UUID;

public interface SavePlatformAuditLogPort {

    void log(UUID actorUserId,
             String actorEmail,
             String eventType,
             UUID targetTenantId,
             UUID targetUserId,
             String detailsJson,
             String ipAddress,
             String userAgent);
}
