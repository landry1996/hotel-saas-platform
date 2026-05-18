package com.toltect.hotelplatform.audit.application.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AuditLogDto(
        UUID id,
        OffsetDateTime actionAt,
        String actorType,
        String actorIdentifier,
        String action,
        String targetEntity,
        String targetEntityIdentifier,
        String beforeValue,
        String afterValue,
        String tenantCode,
        String requestId,
        String ipAddress,
        String result,
        OffsetDateTime createdAt
) {
}
