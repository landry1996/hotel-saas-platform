package com.toltect.hotelplatform.audit.infrastructure.strategy;

import com.toltect.hotelplatform.audit.domain.model.AuditLogEntry;
import com.toltect.hotelplatform.audit.domain.strategy.CriticalActionAuditStrategy;
import com.toltect.hotelplatform.billing.domain.event.RefundRegisteredEvent;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class RefundRegisteredAuditStrategy implements CriticalActionAuditStrategy {
    @Override
    public boolean supports(Object event) {
        return event instanceof RefundRegisteredEvent;
    }

    @Override
    public AuditLogEntry toAuditEntry(Object event) {
        RefundRegisteredEvent refund = (RefundRegisteredEvent) event;
        OffsetDateTime now = OffsetDateTime.now();
        return new AuditLogEntry(UUID.randomUUID(), now, "SYSTEM", "billing", "REFUND_REGISTERED", "Payment", refund.paymentId().toString(), null, "amount=" + refund.amount() + ", reason=" + refund.reason(), null, null, null, "SUCCESS", now);
    }
}
