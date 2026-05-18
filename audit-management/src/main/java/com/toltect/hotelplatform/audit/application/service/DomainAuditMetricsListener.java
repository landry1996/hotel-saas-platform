package com.toltect.hotelplatform.audit.application.service;

import com.toltect.hotelplatform.billing.domain.event.PaymentRegisteredEvent;
import com.toltect.hotelplatform.billing.domain.event.RefundRegisteredEvent;
import com.toltect.hotelplatform.booking.domain.event.GuestCheckedInEvent;
import com.toltect.hotelplatform.booking.domain.event.GuestCheckedOutEvent;
import com.toltect.hotelplatform.booking.domain.event.ReservationCancelledEvent;
import com.toltect.hotelplatform.booking.domain.event.ReservationCreatedEvent;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantContextHolder;
import com.toltect.hotelplatform.technical.observability.TenantMetricsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DomainAuditMetricsListener {
    private final TenantMetricsService tenantMetricsService;

    @EventListener
    public void onReservationCreated(ReservationCreatedEvent event) {
        tenantMetricsService.countDomainEvent(TenantContextHolder.getTenantCode(), "ReservationCreatedEvent");
    }

    @EventListener
    public void onGuestCheckedIn(GuestCheckedInEvent event) {
        tenantMetricsService.countDomainEvent(TenantContextHolder.getTenantCode(), "GuestCheckedInEvent");
    }

    @EventListener
    public void onPaymentRegistered(PaymentRegisteredEvent event) {
        tenantMetricsService.countDomainEvent(TenantContextHolder.getTenantCode(), "PaymentRegisteredEvent");
    }

    @EventListener
    public void onRefundRegistered(RefundRegisteredEvent event) {
        tenantMetricsService.countDomainEvent(TenantContextHolder.getTenantCode(), "RefundRegisteredEvent");
    }

    @EventListener
    public void onGuestCheckedOut(GuestCheckedOutEvent event) {
        tenantMetricsService.countDomainEvent(TenantContextHolder.getTenantCode(), "GuestCheckedOutEvent");
    }

    @EventListener
    public void onReservationCancelled(ReservationCancelledEvent event) {
        tenantMetricsService.countDomainEvent(TenantContextHolder.getTenantCode(), "ReservationCancelledEvent");
    }
}
