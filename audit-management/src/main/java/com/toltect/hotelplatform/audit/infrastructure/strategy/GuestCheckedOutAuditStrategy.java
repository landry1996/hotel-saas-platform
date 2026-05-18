package com.toltect.hotelplatform.audit.infrastructure.strategy;

import com.toltect.hotelplatform.audit.domain.model.AuditLogEntry;
import com.toltect.hotelplatform.audit.domain.strategy.CriticalActionAuditStrategy;
import com.toltect.hotelplatform.booking.domain.event.GuestCheckedOutEvent;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class GuestCheckedOutAuditStrategy implements CriticalActionAuditStrategy {
    @Override
    public boolean supports(Object event) {
        return event instanceof GuestCheckedOutEvent;
    }

    @Override
    public AuditLogEntry toAuditEntry(Object event) {
        GuestCheckedOutEvent domainEvent = (GuestCheckedOutEvent) event;
        OffsetDateTime now = OffsetDateTime.now();
        return new AuditLogEntry(UUID.randomUUID(), now, "SYSTEM", "DOMAIN_EVENT", "GUEST_CHECKED_OUT",
                "STAY", domainEvent.stayId().toString(), null,
                "reservationId=" + domainEvent.reservationId(), null, null, null, "SUCCESS", now);
    }
}
