package com.toltect.hotelplatform.audit.application.service;

import com.toltect.hotelplatform.audit.domain.model.AuditLogEntry;
import com.toltect.hotelplatform.audit.domain.strategy.CriticalActionAuditStrategy;
import com.toltect.hotelplatform.billing.domain.event.PaymentRegisteredEvent;
import com.toltect.hotelplatform.billing.domain.event.RefundRegisteredEvent;
import com.toltect.hotelplatform.booking.domain.event.GuestCheckedInEvent;
import com.toltect.hotelplatform.booking.domain.event.GuestCheckedOutEvent;
import com.toltect.hotelplatform.booking.domain.event.ReservationCancelledEvent;
import com.toltect.hotelplatform.booking.domain.event.ReservationCreatedEvent;
import com.toltect.hotelplatform.shared.kernel.ids.UuidGenerator;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantContextHolder;
import com.toltect.hotelplatform.technical.security.SecurityFacade;
import com.toltect.hotelplatform.technical.web.RequestContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CriticalActionAuditListener {
    private final List<CriticalActionAuditStrategy> strategies;
    private final AuditApplicationService auditApplicationService;
    private final SecurityFacade securityFacade;


    @EventListener public void onReservationCreated(ReservationCreatedEvent event) { handle(event); }
    @EventListener public void onGuestCheckedIn(GuestCheckedInEvent event) { handle(event); }
    @EventListener public void onGuestCheckedOut(GuestCheckedOutEvent event) { handle(event); }
    @EventListener public void onReservationCancelled(ReservationCancelledEvent event) { handle(event); }
    @EventListener public void onPaymentRegistered(PaymentRegisteredEvent event) { handle(event); }
    @EventListener public void onRefundRegistered(RefundRegisteredEvent event) { handle(event); }

    private void handle(Object event) {
        strategies.stream()
                .filter(strategy -> strategy.supports(event))
                .findFirst()
                .ifPresent(strategy -> {
                    AuditLogEntry entry = strategy.toAuditEntry(event);
                    var requestContext = RequestContextHolder.get().orElse(null);
                    var tenantCode = TenantContextHolder.getTenantCode();
                    var actor = securityFacade.currentUserIdentifier().orElse(entry.actorIdentifier());
                    AuditLogEntry enriched = new AuditLogEntry(
                            entry.id() != null ? entry.id() : UuidGenerator.newUuid(),
                            entry.actionAt() != null ? entry.actionAt() : OffsetDateTime.now(),
                            entry.actorType(),
                            actor,
                            entry.action(),
                            entry.targetEntity(),
                            entry.targetEntityIdentifier(),
                            entry.beforeValue(),
                            entry.afterValue(),
                            tenantCode,
                            requestContext != null ? requestContext.requestId() : null,
                            requestContext != null ? requestContext.clientIp() : null,
                            entry.result(),
                            entry.createdAt() != null ? entry.createdAt() : OffsetDateTime.now()
                    );
                    auditApplicationService.create(enriched);
                });
    }
}
