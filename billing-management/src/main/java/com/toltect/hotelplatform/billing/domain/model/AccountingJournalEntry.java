package com.toltect.hotelplatform.billing.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AccountingJournalEntry(
        UUID id,
        UUID invoiceId,
        UUID paymentId,
        UUID refundId,
        String journalCode,
        String reference,
        String description,
        BigDecimal totalDebit,
        BigDecimal totalCredit,
        String currency,
        OffsetDateTime postedAt,
        OffsetDateTime createdAt
) {}
