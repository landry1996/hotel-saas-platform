package com.toltect.hotelplatform.housekeeping.domain.event;

import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record HousekeepingTaskCompletedEvent(
        UUID taskId,
        UUID roomId,
        UUID assignedStaffId,
        Instant occurredAt
) implements DomainEvent {}
