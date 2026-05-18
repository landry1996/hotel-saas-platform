package com.toltect.hotelplatform.notification.infrastructure.strategy;

import com.toltect.hotelplatform.booking.domain.event.ReservationCreatedEvent;
import com.toltect.hotelplatform.notification.domain.model.Notification;
import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.model.NotificationStatus;
import com.toltect.hotelplatform.notification.domain.strategy.DomainNotificationStrategy;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class ReservationCreatedNotificationStrategy implements DomainNotificationStrategy {
    @Override
    public boolean supports(Object event) {
        return event instanceof ReservationCreatedEvent;
    }

    @Override
    public Notification toNotification(Object event) {
        ReservationCreatedEvent domainEvent = (ReservationCreatedEvent) event;
        OffsetDateTime now = OffsetDateTime.now();
        return new Notification(
                UUID.randomUUID(),
                "RESERVATION_CREATED",
                NotificationChannel.INTERNAL,
                "guest:" + domainEvent.guestId(),
                "Réservation confirmée",
                "Votre réservation " + domainEvent.reservationId() + " a été créée avec succès.",
                NotificationStatus.SENT,
                domainEvent.reservationId().toString(),
                now,
                now
        );
    }
}
