package com.toltect.hotelplatform.notification.infrastructure.persistence;

import com.toltect.hotelplatform.notification.domain.model.Notification;
import com.toltect.hotelplatform.notification.infrastructure.persistence.entity.NotificationJpaEntity;

public final class NotificationPersistenceMapper {
    private NotificationPersistenceMapper() {
    }

    public static NotificationJpaEntity toEntity(Notification notification) {
        NotificationJpaEntity entity = new NotificationJpaEntity();
        entity.setId(notification.id());
        entity.setType(notification.type());
        entity.setChannel(notification.channel());
        entity.setRecipient(notification.recipient());
        entity.setSujet(notification.subject());
        entity.setContent(notification.content());
        entity.setStatus(notification.status());
        entity.setReference(notification.reference());
        entity.setCreatedAt(notification.createdAt());
        entity.setUpdatedAt(notification.updatedAt());
        return entity;
    }

    public static Notification toDomain(NotificationJpaEntity entity) {
        return new Notification(entity.getId(), entity.getType(), entity.getChannel(), entity.getRecipient(), entity.getSujet(), entity.getContent(), entity.getStatus(), entity.getReference(), entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
