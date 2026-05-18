package com.toltect.hotelplatform.notification.infrastructure.strategy;

import com.toltect.hotelplatform.finance.domain.event.ApprovalApprovedEvent;
import com.toltect.hotelplatform.notification.domain.model.Notification;
import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.model.NotificationStatus;
import com.toltect.hotelplatform.notification.domain.strategy.DomainNotificationStrategy;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class ApprovalApprovedNotificationStrategy implements DomainNotificationStrategy {
    @Override
    public boolean supports(Object event) {
        return event instanceof ApprovalApprovedEvent;
    }

    @Override
    public Notification toNotification(Object event) {
        ApprovalApprovedEvent domainEvent = (ApprovalApprovedEvent) event;
        OffsetDateTime now = OffsetDateTime.now();
        return new Notification(
                UUID.randomUUID(),
                "APPROVAL_APPROVED",
                NotificationChannel.INTERNAL,
                "requester:" + domainEvent.approvedBy(),
                "Action approuvée",
                "La demande d'approbation " + domainEvent.approvalRequestId() + " a été approuvée.",
                NotificationStatus.PENDING,
                domainEvent.approvalRequestId().toString(),
                now,
                now
        );
    }
}
