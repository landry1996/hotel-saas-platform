package com.toltect.hotelplatform.notification.infrastructure.strategy;

import com.toltect.hotelplatform.billing.domain.event.RefundRegisteredEvent;
import com.toltect.hotelplatform.notification.domain.model.Notification;
import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.model.NotificationStatus;
import com.toltect.hotelplatform.notification.domain.strategy.DomainNotificationStrategy;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class RefundRegisteredNotificationStrategy implements DomainNotificationStrategy {
    @Override
    public boolean supports(Object event) {
        return event instanceof RefundRegisteredEvent;
    }

    @Override
    public Notification toNotification(Object event) {
        RefundRegisteredEvent refund = (RefundRegisteredEvent) event;
        OffsetDateTime now = OffsetDateTime.now();
        return new Notification(UUID.randomUUID(), "REFUND_REGISTERED", NotificationChannel.EMAIL, "billing@tenant.local", "Refund registered", "Refund registered for payment %s amount %s".formatted(refund.paymentId(), refund.amount()), NotificationStatus.PENDING, refund.refundId().toString(), now, now);
    }
}
