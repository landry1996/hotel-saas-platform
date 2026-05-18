package com.toltect.hotelplatform.notification.infrastructure.strategy;

import com.toltect.hotelplatform.finance.domain.event.PeriodClosingStartedEvent;
import com.toltect.hotelplatform.notification.domain.model.Notification;
import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.model.NotificationStatus;
import com.toltect.hotelplatform.notification.domain.strategy.DomainNotificationStrategy;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class PeriodClosingStartedNotificationStrategy implements DomainNotificationStrategy {
    @Override public boolean supports(Object event) { return event instanceof PeriodClosingStartedEvent; }
    @Override public Notification toNotification(Object event) {
        PeriodClosingStartedEvent e = (PeriodClosingStartedEvent) event;
        OffsetDateTime now = OffsetDateTime.now();
        return new Notification(UUID.randomUUID(),
                "PERIOD_CLOSING_STARTED", NotificationChannel.INTERNAL,
                "finance-approvers", "Clôture comptable démarrée",
                "Une clôture comptable a été initiée pour la période " + e.periodId() + ".",
                NotificationStatus.PENDING, e.closingJobId().toString(), now, now);
    }
}
