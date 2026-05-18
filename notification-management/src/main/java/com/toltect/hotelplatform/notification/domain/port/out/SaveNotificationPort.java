package com.toltect.hotelplatform.notification.domain.port.out;

import com.toltect.hotelplatform.notification.domain.model.Notification;

public interface SaveNotificationPort {
    Notification save(Notification notification);
}
