package com.toltect.hotelplatform.notification.infrastructure.strategy;

import com.toltect.hotelplatform.finance.domain.event.PeriodClosingExecutedEvent;
import com.toltect.hotelplatform.notification.domain.model.Notification;
import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.model.NotificationStatus;
import com.toltect.hotelplatform.notification.domain.strategy.DomainNotificationStrategy;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class PeriodClosingExecutedNotificationStrategy implements DomainNotificationStrategy {
    @Override public boolean supports(Object event) { return event instanceof PeriodClosingExecutedEvent; }
    @Override public Notification toNotification(Object event) {
        PeriodClosingExecutedEvent e = (PeriodClosingExecutedEvent) event;
        OffsetDateTime now = OffsetDateTime.now();
        return new Notification(UUID.randomUUID(),
                "PERIOD_CLOSING_EXECUTED", NotificationChannel.INTERNAL,
                "finance-owners", "Clôture comptable exécutée",
                "La clôture comptable a été exécutée pour la période " + e.periodId() + ".",
                NotificationStatus.PENDING, e.closingJobId().toString(), now, now);
    }
}
