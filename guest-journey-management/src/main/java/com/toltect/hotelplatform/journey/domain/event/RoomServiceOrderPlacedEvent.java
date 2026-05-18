package com.toltect.hotelplatform.journey.domain.event;

import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Published when a guest places a room service order.
 * Restaurant-management can listen to pick up the handoff.
 */
public record RoomServiceOrderPlacedEvent(
        UUID orderId,
        UUID roomId,
        UUID guestId,
        int itemCount,
        Instant occurredAt
) implements DomainEvent {}
