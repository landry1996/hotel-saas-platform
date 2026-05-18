package com.toltect.hotelplatform.notification.infrastructure.dispatch;

import com.toltect.hotelplatform.notification.domain.model.Notification;
import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.port.out.NotificationDispatchPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingInternalNotificationDispatchAdapter implements NotificationDispatchPort {
    private static final Logger log = LoggerFactory.getLogger(LoggingInternalNotificationDispatchAdapter.class);

    @Override
    public boolean supports(Notification notification) {
        return notification.channel() == NotificationChannel.INTERNAL;
    }

    @Override
    public boolean dispatch(Notification notification) {
        log.info("INTERNAL notification reference={} subject={}", notification.reference(), notification.subject());
        return true;
    }
}
