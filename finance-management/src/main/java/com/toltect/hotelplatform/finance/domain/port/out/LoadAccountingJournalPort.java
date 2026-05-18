package com.toltect.hotelplatform.finance.domain.port.out;

import com.toltect.hotelplatform.billing.domain.model.AccountingJournalEntry;

import java.time.LocalDate;
import java.util.List;

public interface LoadAccountingJournalPort {
    List<AccountingJournalEntry> loadBetween(LocalDate fromDate, LocalDate toDate);
}
