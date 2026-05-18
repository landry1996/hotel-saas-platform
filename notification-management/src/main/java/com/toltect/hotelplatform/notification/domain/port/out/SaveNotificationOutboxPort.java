package com.toltect.hotelplatform.notification.domain.port.out;

import com.toltect.hotelplatform.notification.domain.model.NotificationOutboxMessage;

public interface SaveNotificationOutboxPort {
    NotificationOutboxMessage save(NotificationOutboxMessage message);
}
