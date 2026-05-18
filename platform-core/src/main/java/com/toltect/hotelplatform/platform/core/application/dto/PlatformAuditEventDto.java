package com.toltect.hotelplatform.platform.core.application.dto;

import java.time.Instant;
import java.util.UUID;

public record PlatformAuditEventDto(
        UUID id,
        String eventType,
        UUID actorUserId,
        String actorEmail,
        UUID targetTenantId,
        UUID targetUserId,
        String detailsJson,
        String ipAddress,
        String userAgent,
        Instant occurredAt
) {}
