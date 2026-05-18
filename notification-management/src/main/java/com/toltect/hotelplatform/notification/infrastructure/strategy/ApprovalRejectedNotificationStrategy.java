package com.toltect.hotelplatform.notification.infrastructure.strategy;

import com.toltect.hotelplatform.finance.domain.event.ApprovalRejectedEvent;
import com.toltect.hotelplatform.notification.domain.model.Notification;
import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.model.NotificationStatus;
import com.toltect.hotelplatform.notification.domain.strategy.DomainNotificationStrategy;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class ApprovalRejectedNotificationStrategy implements DomainNotificationStrategy {
    @Override
    public boolean supports(Object event) {
        return event instanceof ApprovalRejectedEvent;
    }

    @Override
    public Notification toNotification(Object event) {
        ApprovalRejectedEvent domainEvent = (ApprovalRejectedEvent) event;
        OffsetDateTime now = OffsetDateTime.now();
        return new Notification(
                UUID.randomUUID(),
                "APPROVAL_REJECTED",
                NotificationChannel.INTERNAL,
                "requester:" + domainEvent.rejectedBy(),
                "Action rejetée",
                "La demande d'approbation " + domainEvent.approvalRequestId() + " a été rejetée.",
                NotificationStatus.PENDING,
                domainEvent.approvalRequestId().toString(),
                now,
                now
        );
    }
}
