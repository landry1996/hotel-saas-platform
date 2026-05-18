package com.toltect.hotelplatform.notification.infrastructure.dispatch;

import com.toltect.hotelplatform.notification.domain.model.Notification;
import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.port.out.NotificationDispatchPort;
import com.toltect.hotelplatform.notification.infrastructure.config.NotificationDispatchProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class TwilioSmsNotificationDispatchAdapter implements NotificationDispatchPort {
    private static final Logger log = LoggerFactory.getLogger(TwilioSmsNotificationDispatchAdapter.class);
    private final RestClient restClient;
    private final NotificationDispatchProperties properties;

    public TwilioSmsNotificationDispatchAdapter(NotificationDispatchProperties properties) {
        this.properties = properties;
        this.restClient = RestClient.builder().baseUrl(properties.getSms().getEndpoint() == null ? "https://api.twilio.com" : properties.getSms().getEndpoint()).build();
    }

    @Override
    public boolean supports(Notification notification) {
        return notification.channel() == NotificationChannel.SMS && properties.getSms().isEnabled();
    }

    @Override
    public boolean dispatch(Notification notification) {
        try {
            String path = "/2010-04-01/Accounts/%s/Messages.json".formatted(properties.getSms().getAccountSid());
            restClient.post()
                    .uri(path)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body("To=%s&From=%s&Body=%s".formatted(notification.recipient(), properties.getSms().getFromNumber(), notification.content()))
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (Exception exception) {
            log.error("SMS dispatch failed for notification {}", notification.id(), exception);
            return false;
        }
    }
}
