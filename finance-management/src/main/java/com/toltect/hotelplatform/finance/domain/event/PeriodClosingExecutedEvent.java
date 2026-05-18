package com.toltect.hotelplatform.finance.domain.event;

import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record PeriodClosingExecutedEvent(
        UUID closingJobId,
        UUID tenantId,
        UUID periodId,
        UUID executedBy,
        Instant occurredAt
) implements DomainEvent {}
