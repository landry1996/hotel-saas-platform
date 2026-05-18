package com.toltect.hotelplatform.housekeeping.domain.event;

import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;
import com.toltect.hotelplatform.housekeeping.domain.model.MaintenancePriority;

import java.time.Instant;
import java.util.UUID;

public record MaintenanceRequestCreatedEvent(
        UUID requestId,
        UUID roomId,
        MaintenancePriority priority,
        Instant occurredAt
) implements DomainEvent {}
