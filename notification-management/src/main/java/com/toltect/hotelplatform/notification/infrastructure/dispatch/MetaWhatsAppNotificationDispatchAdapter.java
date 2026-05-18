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

import java.util.Map;

@Component
public class MetaWhatsAppNotificationDispatchAdapter implements NotificationDispatchPort {
    private static final Logger log = LoggerFactory.getLogger(MetaWhatsAppNotificationDispatchAdapter.class);
    private final RestClient restClient;
    private final NotificationDispatchProperties properties;

    public MetaWhatsAppNotificationDispatchAdapter(NotificationDispatchProperties properties) {
        this.properties = properties;
        this.restClient = RestClient.builder().baseUrl(properties.getWhatsapp().getEndpoint() == null ? "https://graph.facebook.com" : properties.getWhatsapp().getEndpoint()).build();
    }

    @Override
    public boolean supports(Notification notification) {
        return notification.channel() == NotificationChannel.WHATSAPP && properties.getWhatsapp().isEnabled();
    }

    @Override
    public boolean dispatch(Notification notification) {
        try {
            String path = "/v20.0/%s/messages".formatted(properties.getWhatsapp().getPhoneNumberId());
            restClient.post()
                    .uri(path)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + properties.getWhatsapp().getAccessToken())
                    .body(Map.of(
                            "messaging_product", "whatsapp",
                            "to", notification.recipient(),
                            "type", "text",
                            "text", Map.of("body", notification.content())
                    ))
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (Exception exception) {
            log.error("WhatsApp dispatch failed for notification {}", notification.id(), exception);
            return false;
        }
    }
}
