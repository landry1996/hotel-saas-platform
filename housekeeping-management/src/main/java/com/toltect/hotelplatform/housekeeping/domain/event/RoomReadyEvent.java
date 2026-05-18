package com.toltect.hotelplatform.housekeeping.domain.event;

import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record RoomReadyEvent(
        UUID roomId,
        UUID inspectionId,
        Instant occurredAt
) implements DomainEvent {}
