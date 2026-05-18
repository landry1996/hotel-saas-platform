package com.toltect.hotelplatform.audit.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AuditLogEntry(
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
