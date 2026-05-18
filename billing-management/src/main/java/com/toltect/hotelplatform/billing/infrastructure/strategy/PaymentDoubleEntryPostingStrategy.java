package com.toltect.hotelplatform.billing.infrastructure.strategy;

import com.toltect.hotelplatform.billing.domain.model.*;
import com.toltect.hotelplatform.billing.domain.strategy.DoubleEntryPostingStrategy;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Component
public class PaymentDoubleEntryPostingStrategy implements DoubleEntryPostingStrategy {
    @Override
    public boolean supports(Object source) { return source instanceof Payment; }

    @Override
    public List<AccountingEntryLine> buildLines(AccountingJournalEntry journalEntry, Object source) {
        Payment payment = (Payment) source;
        AccountingAccountCode settlementAccount = switch (payment.method()) {
            case CASH -> AccountingAccountCode.CASH;
            case MOBILE_MONEY -> AccountingAccountCode.MOBILE_MONEY;
            default -> AccountingAccountCode.BANK;
        };
        OffsetDateTime now = OffsetDateTime.now();
        return List.of(
                new AccountingEntryLine(UUID.randomUUID(), journalEntry.id(), settlementAccount, AccountingEntryType.DEBIT, payment.amount(), "Payment settlement", now),
                new AccountingEntryLine(UUID.randomUUID(), journalEntry.id(), AccountingAccountCode.ACCOUNTS_RECEIVABLE, AccountingEntryType.CREDIT, payment.amount(), "Receivable clearance", now)
        );
    }
}
