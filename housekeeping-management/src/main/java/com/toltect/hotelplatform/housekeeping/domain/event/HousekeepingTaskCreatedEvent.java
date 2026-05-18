package com.toltect.hotelplatform.housekeeping.domain.event;

import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;
import com.toltect.hotelplatform.housekeeping.domain.model.TaskType;

import java.time.Instant;
import java.util.UUID;

public record HousekeepingTaskCreatedEvent(
        UUID taskId,
        UUID roomId,
        TaskType type,
        Instant occurredAt
) implements DomainEvent {}
