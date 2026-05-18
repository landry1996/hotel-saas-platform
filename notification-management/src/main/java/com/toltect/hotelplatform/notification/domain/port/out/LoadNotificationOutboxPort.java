package com.toltect.hotelplatform.notification.domain.port.out;

import com.toltect.hotelplatform.notification.domain.model.NotificationOutboxMessage;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface LoadNotificationOutboxPort {
    List<NotificationOutboxMessage> loadDispatchable(OffsetDateTime now, int limit);
    List<NotificationOutboxMessage> loadByNotificationId(UUID notificationId);
}
