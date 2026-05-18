package com.toltect.hotelplatform.notification.application.service;

import com.toltect.hotelplatform.billing.domain.event.PaymentRegisteredEvent;
import com.toltect.hotelplatform.billing.domain.event.RefundRegisteredEvent;
import com.toltect.hotelplatform.booking.domain.event.GuestCheckedInEvent;
import com.toltect.hotelplatform.booking.domain.event.GuestCheckedOutEvent;
import com.toltect.hotelplatform.booking.domain.event.ReservationCancelledEvent;
import com.toltect.hotelplatform.booking.domain.event.ReservationCreatedEvent;
import com.toltect.hotelplatform.finance.domain.event.ApprovalApprovedEvent;
import com.toltect.hotelplatform.finance.domain.event.ApprovalRejectedEvent;
import com.toltect.hotelplatform.finance.domain.event.ApprovalRequestedEvent;
import com.toltect.hotelplatform.finance.domain.event.PeriodClosingExecutedEvent;
import com.toltect.hotelplatform.finance.domain.event.PeriodClosingStartedEvent;
import com.toltect.hotelplatform.notification.domain.strategy.DomainNotificationStrategy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DomainEventNotificationListener {
    private final List<DomainNotificationStrategy> strategies;
    private final NotificationApplicationService notificationApplicationService;

    public DomainEventNotificationListener(List<DomainNotificationStrategy> strategies,
                                           NotificationApplicationService notificationApplicationService) {
        this.strategies = strategies;
        this.notificationApplicationService = notificationApplicationService;
    }

    @EventListener
    public void onReservationCreated(ReservationCreatedEvent event) { handle(event); }

    @EventListener
    public void onGuestCheckedIn(GuestCheckedInEvent event) { handle(event); }

    @EventListener
    public void onGuestCheckedOut(GuestCheckedOutEvent event) { handle(event); }

    @EventListener
    public void onReservationCancelled(ReservationCancelledEvent event) { handle(event); }

    @EventListener
    public void onPaymentRegistered(PaymentRegisteredEvent event) { handle(event); }

    @EventListener
    public void onRefundRegistered(RefundRegisteredEvent event) { handle(event); }

    @EventListener
    public void onApprovalRequested(ApprovalRequestedEvent event) { handle(event); }

    @EventListener
    public void onApprovalApproved(ApprovalApprovedEvent event) { handle(event); }

    @EventListener
    public void onApprovalRejected(ApprovalRejectedEvent event) { handle(event); }

    @EventListener
    public void onPeriodClosingStarted(PeriodClosingStartedEvent event) { handle(event); }

    @EventListener
    public void onPeriodClosingExecuted(PeriodClosingExecutedEvent event) { handle(event); }

    private void handle(Object event) {
        strategies.stream()
                .filter(strategy -> strategy.supports(event))
                .findFirst()
                .ifPresent(strategy -> notificationApplicationService.create(strategy.toNotification(event)));
    }
}
