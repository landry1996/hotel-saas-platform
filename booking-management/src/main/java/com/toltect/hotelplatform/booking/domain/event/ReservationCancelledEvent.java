package com.toltect.hotelplatform.booking.domain.event;

import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record ReservationCancelledEvent(UUID reservationId, UUID guestId, UUID roomId, Instant occurredAt) implements DomainEvent {}
