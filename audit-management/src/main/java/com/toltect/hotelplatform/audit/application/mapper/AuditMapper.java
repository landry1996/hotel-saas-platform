package com.toltect.hotelplatform.audit.application.mapper;

import com.toltect.hotelplatform.audit.application.dto.AuditLogDto;
import com.toltect.hotelplatform.audit.domain.model.AuditLogEntry;

public final class AuditMapper {
    private AuditMapper() {
    }

    public static AuditLogDto toDto(AuditLogEntry entry) {
        return new AuditLogDto(entry.id(),
                entry.actionAt(),
                entry.actorType(),
                entry.actorIdentifier(),
                entry.action(),
                entry.targetEntity(),
                entry.targetEntityIdentifier(),
                entry.beforeValue(),
                entry.afterValue(),
                entry.tenantCode(),
                entry.requestId(),
                entry.ipAddress(),
                entry.result(),
                entry.createdAt());
    }
}
