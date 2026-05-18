package com.toltect.hotelplatform.notification.infrastructure.persistence;

import com.toltect.hotelplatform.notification.domain.model.NotificationOutboxMessage;
import com.toltect.hotelplatform.notification.infrastructure.persistence.entity.NotificationOutboxJpaEntity;

public final class NotificationOutboxPersistenceMapper {
    private NotificationOutboxPersistenceMapper() {}

    public static NotificationOutboxMessage toDomain(NotificationOutboxJpaEntity entity) {
        return new NotificationOutboxMessage(entity.getId(), entity.getNotificationId(), entity.getEventType(), entity.getChannel(), entity.getRecipient(),
                entity.getSubject(), entity.getContent(), entity.getTenantCode(), entity.getAttemptCount(), entity.getNextAttemptAt(), entity.getStatus(),
                entity.getLastError(), entity.getCreatedAt(), entity.getUpdatedAt());
    }

    public static NotificationOutboxJpaEntity toEntity(NotificationOutboxMessage message) {
        NotificationOutboxJpaEntity entity = new NotificationOutboxJpaEntity();
        entity.setId(message.id());
        entity.setNotificationId(message.notificationId());
        entity.setEventType(message.eventType());
        entity.setChannel(message.channel());
        entity.setRecipient(message.recipient());
        entity.setSubject(message.subject());
        entity.setContent(message.content());
        entity.setTenantCode(message.tenantCode());
        entity.setAttemptCount(message.attemptCount());
        entity.setNextAttemptAt(message.nextAttemptAt());
        entity.setStatus(message.status());
        entity.setLastError(message.lastError());
        entity.setCreatedAt(message.createdAt());
        entity.setUpdatedAt(message.updatedAt());
        return entity;
    }
}
