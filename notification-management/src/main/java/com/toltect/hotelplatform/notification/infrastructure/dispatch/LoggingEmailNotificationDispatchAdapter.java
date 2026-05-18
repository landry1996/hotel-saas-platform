package com.toltect.hotelplatform.notification.infrastructure.dispatch;

import com.toltect.hotelplatform.notification.domain.model.Notification;
import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.port.out.NotificationDispatchPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingEmailNotificationDispatchAdapter implements NotificationDispatchPort {
    private static final Logger log = LoggerFactory.getLogger(LoggingEmailNotificationDispatchAdapter.class);

    @Override
    public boolean supports(Notification notification) {
        return notification.channel() == NotificationChannel.EMAIL;
    }

    @Override
    public boolean dispatch(Notification notification) {
        log.info("EMAIL dispatch to={} subject={} reference={}", notification.recipient(), notification.subject(), notification.reference());
        return true;
    }
}
