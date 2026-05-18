package com.toltect.hotelplatform.notification.infrastructure.strategy;

import com.toltect.hotelplatform.booking.domain.event.GuestCheckedInEvent;
import com.toltect.hotelplatform.notification.domain.model.Notification;
import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.model.NotificationStatus;
import com.toltect.hotelplatform.notification.domain.strategy.DomainNotificationStrategy;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class GuestCheckedInNotificationStrategy implements DomainNotificationStrategy {
    @Override
    public boolean supports(Object event) {
        return event instanceof GuestCheckedInEvent;
    }

    @Override
    public Notification toNotification(Object event) {
        GuestCheckedInEvent domainEvent = (GuestCheckedInEvent) event;
        OffsetDateTime now = OffsetDateTime.now();
        return new Notification(
                UUID.randomUUID(),
                "GUEST_CHECKED_IN",
                NotificationChannel.INTERNAL,
                "stay:" + domainEvent.stayId(),
                "Check-in enregistré",
                "Le check-in pour la réservation " + domainEvent.reservationId() + " a été enregistré.",
                NotificationStatus.SENT,
                domainEvent.stayId().toString(),
                now,
                now
        );
    }
}
