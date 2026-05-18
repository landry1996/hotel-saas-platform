package com.toltect.hotelplatform.finance.domain.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AccountingPeriod(
        UUID id,
        String code,
        LocalDate startDate,
        LocalDate endDate,
        AccountingPeriodStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
