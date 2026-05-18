package com.toltect.hotelplatform.audit.infrastructure.persistence;

import com.toltect.hotelplatform.audit.domain.model.AuditLogEntry;
import com.toltect.hotelplatform.audit.infrastructure.persistence.entity.AuditLogJpaEntity;

public final class AuditPersistenceMapper {
    private AuditPersistenceMapper() {
    }

    public static AuditLogJpaEntity toEntity(AuditLogEntry entry) {
        AuditLogJpaEntity entity = new AuditLogJpaEntity();
        entity.setId(entry.id());
        entity.setActionAt(entry.actionAt());
        entity.setActorType(entry.actorType());
        entity.setActorIdentifier(entry.actorIdentifier());
        entity.setAction(entry.action());
        entity.setTargetEntity(entry.targetEntity());
        entity.setTargetEntityIdentifier(entry.targetEntityIdentifier());
        entity.setBeforeValue(entry.beforeValue());
        entity.setAfterValue(entry.afterValue());
        entity.setTenantCode(entry.tenantCode());
        entity.setRequestId(entry.requestId());
        entity.setIpAddress(entry.ipAddress());
        entity.setResult(entry.result());
        entity.setCreatedAt(entry.createdAt());
        return entity;
    }

    public static AuditLogEntry toDomain(AuditLogJpaEntity entity) {
        return new AuditLogEntry(entity.getId(), entity.getActionAt(), entity.getActorType(), entity.getActorIdentifier(), entity.getAction(), entity.getTargetEntity(), entity.getTargetEntityIdentifier(), entity.getBeforeValue(), entity.getAfterValue(), entity.getTenantCode(), entity.getRequestId(), entity.getIpAddress(), entity.getResult(), entity.getCreatedAt());
    }
}
