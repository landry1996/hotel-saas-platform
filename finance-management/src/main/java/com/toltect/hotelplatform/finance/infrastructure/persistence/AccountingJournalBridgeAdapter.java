package com.toltect.hotelplatform.finance.infrastructure.persistence;

import com.toltect.hotelplatform.billing.domain.model.AccountingJournalEntry;
import com.toltect.hotelplatform.billing.domain.port.out.LoadAccountingJournalEntryPort;
import com.toltect.hotelplatform.finance.domain.port.out.LoadAccountingJournalPort;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class AccountingJournalBridgeAdapter implements LoadAccountingJournalPort {
    private final LoadAccountingJournalEntryPort delegate;
    public AccountingJournalBridgeAdapter(LoadAccountingJournalEntryPort delegate) {
        this.delegate = delegate;
    }
    @Override
    public List<AccountingJournalEntry> loadBetween(LocalDate fromDate, LocalDate toDate) {
        return delegate.loadBetween(fromDate.atStartOfDay().atOffset(java.time.ZoneOffset.UTC), toDate.plusDays(1).atStartOfDay().atOffset(java.time.ZoneOffset.UTC));
    }
}
