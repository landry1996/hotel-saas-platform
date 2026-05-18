package com.toltect.hotelplatform.notification.infrastructure.strategy;

import com.toltect.hotelplatform.finance.domain.event.ApprovalRequestedEvent;
import com.toltect.hotelplatform.notification.domain.model.Notification;
import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.model.NotificationStatus;
import com.toltect.hotelplatform.notification.domain.strategy.DomainNotificationStrategy;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class ApprovalRequestedNotificationStrategy implements DomainNotificationStrategy {
    @Override
    public boolean supports(Object event) {
        return event instanceof ApprovalRequestedEvent;
    }

    @Override
    public Notification toNotification(Object event) {
        ApprovalRequestedEvent domainEvent = (ApprovalRequestedEvent) event;
        OffsetDateTime now = OffsetDateTime.now();
        return new Notification(
                UUID.randomUUID(),
                "APPROVAL_REQUESTED",
                NotificationChannel.INTERNAL,
                "approver:" + domainEvent.approverScope(),
                "Validation requise",
                "Une action sensible de type " + domainEvent.actionType() + " nécessite une approbation.",
                NotificationStatus.PENDING,
                domainEvent.id().toString(),
                now,
                now
        );
    }
}
