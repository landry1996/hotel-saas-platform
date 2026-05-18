package com.toltect.hotelplatform.billing.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AccountingEntryLine(
        UUID id,
        UUID journalEntryId,
        AccountingAccountCode accountCode,
        AccountingEntryType entryType,
        BigDecimal amount,
        String description,
        OffsetDateTime createdAt
) {}
