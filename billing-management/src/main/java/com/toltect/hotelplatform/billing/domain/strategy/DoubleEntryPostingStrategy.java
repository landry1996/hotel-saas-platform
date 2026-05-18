package com.toltect.hotelplatform.billing.domain.strategy;

import com.toltect.hotelplatform.billing.domain.model.*;

import java.util.List;

public interface DoubleEntryPostingStrategy {
    boolean supports(Object source);
    List<AccountingEntryLine> buildLines(AccountingJournalEntry journalEntry, Object source);
}
