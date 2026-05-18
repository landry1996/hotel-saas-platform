package com.toltect.hotelplatform.billing.infrastructure.strategy;

import com.toltect.hotelplatform.billing.domain.model.*;
import com.toltect.hotelplatform.billing.domain.strategy.DoubleEntryPostingStrategy;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Component
public class RefundDoubleEntryPostingStrategy implements DoubleEntryPostingStrategy {
    @Override
    public boolean supports(Object source) { return source instanceof Refund; }

    @Override
    public List<AccountingEntryLine> buildLines(AccountingJournalEntry journalEntry, Object source) {
        Refund refund = (Refund) source;
        OffsetDateTime now = OffsetDateTime.now();
        return List.of(
                new AccountingEntryLine(UUID.randomUUID(), journalEntry.id(), AccountingAccountCode.REFUND_EXPENSE, AccountingEntryType.DEBIT, refund.amount(), "Refund expense", now),
                new AccountingEntryLine(UUID.randomUUID(), journalEntry.id(), AccountingAccountCode.BANK, AccountingEntryType.CREDIT, refund.amount(), "Refund payout", now)
        );
    }
}
