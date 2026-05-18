package com.toltect.hotelplatform.notification.infrastructure.dispatch;

import com.toltect.hotelplatform.notification.domain.model.Notification;
import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.port.out.NotificationDispatchPort;
import com.toltect.hotelplatform.notification.infrastructure.config.NotificationDispatchProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnBean(JavaMailSender.class)
public class SmtpEmailNotificationDispatchAdapter implements NotificationDispatchPort {
    private static final Logger log = LoggerFactory.getLogger(SmtpEmailNotificationDispatchAdapter.class);
    private final JavaMailSender mailSender;
    private final NotificationDispatchProperties properties;

    public SmtpEmailNotificationDispatchAdapter(JavaMailSender mailSender, NotificationDispatchProperties properties) {
        this.mailSender = mailSender;
        this.properties = properties;
    }

    @Override
    public boolean supports(Notification notification) {
        return notification.channel() == NotificationChannel.EMAIL && properties.getEmail().isEnabled();
    }

    @Override
    public boolean dispatch(Notification notification) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(notification.recipient());
            message.setFrom(properties.getEmail().getFromAddress());
            message.setSubject(notification.subject());
            message.setText(notification.content());
            mailSender.send(message);
            return true;
        } catch (Exception exception) {
            log.error("SMTP email dispatch failed for notification {}", notification.id(), exception);
            return false;
        }
    }
}
