package com.toltect.hotelplatform.finance.domain.model;

import java.time.Instant;
import java.util.UUID;

public record AccountingPeriodCloseJob(
        UUID id,
        UUID periodId,
        AccountingPeriodCloseStatus status,
        Instant startedAt,
        Instant completedAt,
        String requestedBy,
        String failureReason,
        Long version
) {
}
