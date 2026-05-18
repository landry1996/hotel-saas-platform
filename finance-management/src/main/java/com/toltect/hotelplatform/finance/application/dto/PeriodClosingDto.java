package com.toltect.hotelplatform.finance.application.dto;

import java.time.Instant;
import java.util.UUID;

public record PeriodClosingDto(UUID id, UUID periodId, String status, Instant startedAt, Instant completedAt, String requestedBy) {
}
