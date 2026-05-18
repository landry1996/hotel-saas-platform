package com.toltect.hotelplatform.notification.infrastructure.strategy;

import com.toltect.hotelplatform.booking.domain.event.GuestCheckedOutEvent;
import com.toltect.hotelplatform.notification.domain.model.Notification;
import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.model.NotificationStatus;
import com.toltect.hotelplatform.notification.domain.strategy.DomainNotificationStrategy;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class GuestCheckedOutNotificationStrategy implements DomainNotificationStrategy {
    @Override
    public boolean supports(Object event) {
        return event instanceof GuestCheckedOutEvent;
    }

    @Override
    public Notification toNotification(Object event) {
        GuestCheckedOutEvent domainEvent = (GuestCheckedOutEvent) event;
        OffsetDateTime now = OffsetDateTime.now();
        return new Notification(
                UUID.randomUUID(),
                "GUEST_CHECKED_OUT",
                NotificationChannel.INTERNAL,
                "stay:" + domainEvent.stayId(),
                "Check-out enregistré",
                "Le check-out pour la réservation " + domainEvent.reservationId() + " a été enregistré.",
                NotificationStatus.SENT,
                domainEvent.stayId().toString(),
                now,
                now
        );
    }
}
