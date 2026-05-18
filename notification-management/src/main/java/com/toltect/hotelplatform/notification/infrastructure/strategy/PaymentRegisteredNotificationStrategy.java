package com.toltect.hotelplatform.notification.infrastructure.strategy;

import com.toltect.hotelplatform.billing.domain.event.PaymentRegisteredEvent;
import com.toltect.hotelplatform.notification.domain.model.Notification;
import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.model.NotificationStatus;
import com.toltect.hotelplatform.notification.domain.strategy.DomainNotificationStrategy;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class PaymentRegisteredNotificationStrategy implements DomainNotificationStrategy {
    @Override
    public boolean supports(Object event) {
        return event instanceof PaymentRegisteredEvent;
    }

    @Override
    public Notification toNotification(Object event) {
        PaymentRegisteredEvent domainEvent = (PaymentRegisteredEvent) event;
        OffsetDateTime now = OffsetDateTime.now();
        return new Notification(
                UUID.randomUUID(),
                "PAYMENT_REGISTERED",
                NotificationChannel.INTERNAL,
                "reservation:" + domainEvent.reservationId(),
                "Paiement enregistré",
                "Un paiement de " + domainEvent.amount() + " " + domainEvent.currency() + " a été enregistré.",
                NotificationStatus.SENT,
                domainEvent.paymentId().toString(),
                now,
                now
        );
    }
}
