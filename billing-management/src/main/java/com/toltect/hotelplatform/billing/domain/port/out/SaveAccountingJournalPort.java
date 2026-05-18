package com.toltect.hotelplatform.billing.domain.port.out;

import com.toltect.hotelplatform.billing.domain.model.AccountingJournalEntry;

public interface SaveAccountingJournalPort {
    AccountingJournalEntry saveJournal(AccountingJournalEntry entry);
}
