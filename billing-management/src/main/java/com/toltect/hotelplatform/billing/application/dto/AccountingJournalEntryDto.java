package com.toltect.hotelplatform.billing.application.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AccountingJournalEntryDto(
        UUID id,
        String journalCode,
        String reference,
        String description,
        BigDecimal totalDebit,
        BigDecimal totalCredit,
        String currency,
        OffsetDateTime postedAt
) {}
