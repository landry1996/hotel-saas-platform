package com.toltect.hotelplatform.billing.domain.port.out;

import com.toltect.hotelplatform.billing.domain.model.AccountingJournalEntry;

import java.time.OffsetDateTime;
import java.util.List;

public interface LoadAccountingJournalEntryPort {
    List<AccountingJournalEntry> loadAll();
    List<AccountingJournalEntry> loadBetween(OffsetDateTime fromInclusive, OffsetDateTime toExclusive);
}
