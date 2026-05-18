package com.toltect.hotelplatform.billing.application.dto;

import com.toltect.hotelplatform.billing.domain.model.AccountingAccountCode;
import com.toltect.hotelplatform.billing.domain.model.AccountingEntryType;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AccountingEntryLineDto(
        UUID id,
        UUID journalEntryId,
        AccountingAccountCode accountCode,
        AccountingEntryType entryType,
        BigDecimal amount,
        String description,
        OffsetDateTime createdAt
) {}
