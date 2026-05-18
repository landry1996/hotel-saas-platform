package com.toltect.hotelplatform.notification.infrastructure.strategy;

import com.toltect.hotelplatform.booking.domain.event.ReservationCancelledEvent;
import com.toltect.hotelplatform.notification.domain.model.Notification;
import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.model.NotificationStatus;
import com.toltect.hotelplatform.notification.domain.strategy.DomainNotificationStrategy;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class ReservationCancelledNotificationStrategy implements DomainNotificationStrategy {
    @Override
    public boolean supports(Object event) {
        return event instanceof ReservationCancelledEvent;
    }

    @Override
    public Notification toNotification(Object event) {
        ReservationCancelledEvent domainEvent = (ReservationCancelledEvent) event;
        OffsetDateTime now = OffsetDateTime.now();
        return new Notification(
                UUID.randomUUID(),
                "RESERVATION_CANCELLED",
                NotificationChannel.INTERNAL,
                "guest:" + domainEvent.guestId(),
                "Réservation annulée",
                "La réservation " + domainEvent.reservationId() + " a été annulée.",
                NotificationStatus.SENT,
                domainEvent.reservationId().toString(),
                now,
                now
        );
    }
}
