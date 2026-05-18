package com.toltect.hotelplatform.booking.domain.event;

import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record GuestCheckedInEvent(UUID stayId, UUID reservationId, Instant occurredAt) implements DomainEvent {
}
