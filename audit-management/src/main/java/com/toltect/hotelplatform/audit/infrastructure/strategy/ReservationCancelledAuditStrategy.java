package com.toltect.hotelplatform.audit.infrastructure.strategy;

import com.toltect.hotelplatform.audit.domain.model.AuditLogEntry;
import com.toltect.hotelplatform.audit.domain.strategy.CriticalActionAuditStrategy;
import com.toltect.hotelplatform.booking.domain.event.ReservationCancelledEvent;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class ReservationCancelledAuditStrategy implements CriticalActionAuditStrategy {
    @Override
    public boolean supports(Object event) {
        return event instanceof ReservationCancelledEvent;
    }

    @Override
    public AuditLogEntry toAuditEntry(Object event) {
        ReservationCancelledEvent domainEvent = (ReservationCancelledEvent) event;
        OffsetDateTime now = OffsetDateTime.now();
        return new AuditLogEntry(UUID.randomUUID(), now, "SYSTEM", "DOMAIN_EVENT", "RESERVATION_CANCELLED",
                "RESERVATION", domainEvent.reservationId().toString(), null,
                "guestId=" + domainEvent.guestId() + ",roomId=" + domainEvent.roomId(),
                null, null, null, "SUCCESS", now);
    }
}
