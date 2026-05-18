package com.toltect.hotelplatform.billing.domain.port.out;

import com.toltect.hotelplatform.billing.domain.model.AccountingEntryLine;

import java.util.List;
import java.util.UUID;

public interface LoadAccountingEntryLinePort {
    List<AccountingEntryLine> loadByJournalEntryId(UUID journalEntryId);
}
