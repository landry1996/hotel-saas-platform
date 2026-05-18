package com.toltect.hotelplatform.finance.domain.event;

import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record PeriodClosingStartedEvent(
        UUID closingJobId,
        UUID tenantId,
        UUID periodId,
        UUID requestedBy,
        Instant occurredAt
) implements DomainEvent {}
