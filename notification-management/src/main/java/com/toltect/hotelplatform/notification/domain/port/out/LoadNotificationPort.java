package com.toltect.hotelplatform.notification.domain.port.out;

import com.toltect.hotelplatform.notification.domain.model.Notification;

import java.util.List;

public interface LoadNotificationPort {
    List<Notification> loadAll();
}
