package com.toltect.hotelplatform.audit.infrastructure.strategy;

import com.toltect.hotelplatform.audit.domain.model.AuditLogEntry;
import com.toltect.hotelplatform.audit.domain.strategy.CriticalActionAuditStrategy;
import com.toltect.hotelplatform.booking.domain.event.GuestCheckedInEvent;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class GuestCheckedInAuditStrategy implements CriticalActionAuditStrategy {
    @Override
    public boolean supports(Object event) {
        return event instanceof GuestCheckedInEvent;
    }

    @Override
    public AuditLogEntry toAuditEntry(Object event) {
        GuestCheckedInEvent domainEvent = (GuestCheckedInEvent) event;
        OffsetDateTime now = OffsetDateTime.now();
        return new AuditLogEntry(UUID.randomUUID(), now, "SYSTEM", "DOMAIN_EVENT", "GUEST_CHECKED_IN", "STAY", domainEvent.stayId().toString(), null, "reservationId=" + domainEvent.reservationId(), null, null, null, "SUCCESS", now);
    }
}
