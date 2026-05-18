package com.toltect.hotelplatform.notification.domain.port.in;

import com.toltect.hotelplatform.notification.application.dto.NotificationDto;
import com.toltect.hotelplatform.notification.application.dto.NotificationOutboxMessageDto;

import java.util.List;
import java.util.UUID;

public interface NotificationQueryUseCase {
    List<NotificationDto> listNotifications();
    List<NotificationOutboxMessageDto> listOutboxByNotificationId(UUID notificationId);
}
