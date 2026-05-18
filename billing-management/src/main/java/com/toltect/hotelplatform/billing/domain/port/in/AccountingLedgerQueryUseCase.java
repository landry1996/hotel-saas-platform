package com.toltect.hotelplatform.billing.domain.port.in;

import com.toltect.hotelplatform.billing.application.dto.AccountingEntryLineDto;
import com.toltect.hotelplatform.billing.application.dto.AccountingJournalEntryDto;

import java.util.List;
import java.util.UUID;

public interface AccountingLedgerQueryUseCase {
    List<AccountingJournalEntryDto> listJournalEntries();
    List<AccountingEntryLineDto> listJournalEntryLines(UUID journalEntryId);
}
