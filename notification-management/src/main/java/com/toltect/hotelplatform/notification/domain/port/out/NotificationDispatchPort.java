package com.toltect.hotelplatform.notification.domain.port.out;

import com.toltect.hotelplatform.notification.domain.model.Notification;

public interface NotificationDispatchPort {
    boolean supports(Notification notification);
    boolean dispatch(Notification notification);
}
