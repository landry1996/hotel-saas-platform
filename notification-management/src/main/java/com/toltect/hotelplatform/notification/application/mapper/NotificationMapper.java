package com.toltect.hotelplatform.notification.application.mapper;

import com.toltect.hotelplatform.notification.application.dto.NotificationDto;
import com.toltect.hotelplatform.notification.domain.model.Notification;

public final class NotificationMapper {
    private NotificationMapper() {
    }

    public static NotificationDto toDto(Notification notification) {
        return new NotificationDto(notification.id(), notification.type(), notification.channel(), notification.recipient(), notification.subject(), notification.content(), notification.status(), notification.reference(), notification.createdAt(), notification.updatedAt());
    }
}
