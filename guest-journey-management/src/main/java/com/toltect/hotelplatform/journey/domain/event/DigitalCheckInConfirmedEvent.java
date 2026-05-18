package com.toltect.hotelplatform.journey.domain.event;

import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record DigitalCheckInConfirmedEvent(
        UUID checkInId,
        UUID reservationId,
        UUID guestId,
        Instant occurredAt
) implements DomainEvent {}
