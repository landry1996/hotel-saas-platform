package com.toltect.hotelplatform.notification.domain.strategy;

import com.toltect.hotelplatform.notification.domain.model.Notification;

public interface DomainNotificationStrategy {
    boolean supports(Object event);
    Notification toNotification(Object event);
}
