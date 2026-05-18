package com.toltect.hotelplatform.journey.domain.event;

import com.toltect.hotelplatform.journey.domain.model.UpsellType;
import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record UpsellAcceptedEvent(
        UUID suggestionId,
        UUID guestId,
        UUID reservationId,
        UpsellType type,
        Instant occurredAt
) implements DomainEvent {}
