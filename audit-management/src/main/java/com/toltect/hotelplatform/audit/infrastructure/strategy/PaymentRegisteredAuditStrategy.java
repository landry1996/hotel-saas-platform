package com.toltect.hotelplatform.audit.infrastructure.strategy;

import com.toltect.hotelplatform.audit.domain.model.AuditLogEntry;
import com.toltect.hotelplatform.audit.domain.strategy.CriticalActionAuditStrategy;
import com.toltect.hotelplatform.billing.domain.event.PaymentRegisteredEvent;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class PaymentRegisteredAuditStrategy implements CriticalActionAuditStrategy {
    @Override
    public boolean supports(Object event) {
        return event instanceof PaymentRegisteredEvent;
    }

    @Override
    public AuditLogEntry toAuditEntry(Object event) {
        PaymentRegisteredEvent domainEvent = (PaymentRegisteredEvent) event;
        OffsetDateTime now = OffsetDateTime.now();
        return new AuditLogEntry(UUID.randomUUID(), now, "SYSTEM", "DOMAIN_EVENT", "PAYMENT_REGISTERED", "PAYMENT", domainEvent.paymentId().toString(), null, "reservationId=" + domainEvent.reservationId() + ",amount=" + domainEvent.amount() + ",currency=" + domainEvent.currency(), null, null, null, domainEvent.status().name(), now);
    }
}
