package com.toltect.hotelplatform.billing.infrastructure.strategy;

import com.toltect.hotelplatform.billing.domain.model.*;
import com.toltect.hotelplatform.billing.domain.strategy.DoubleEntryPostingStrategy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class InvoiceDoubleEntryPostingStrategy implements DoubleEntryPostingStrategy {
    @Override
    public boolean supports(Object source) { return source instanceof Invoice; }

    @Override
    public List<AccountingEntryLine> buildLines(AccountingJournalEntry journalEntry, Object source) {
        Invoice invoice = (Invoice) source;
        OffsetDateTime now = OffsetDateTime.now();
        List<AccountingEntryLine> lines = new ArrayList<>();
        lines.add(new AccountingEntryLine(UUID.randomUUID(), journalEntry.id(), AccountingAccountCode.ACCOUNTS_RECEIVABLE, AccountingEntryType.DEBIT, invoice.amountTtc(), "Invoice receivable", now));
        BigDecimal revenueAmount = invoice.amountHt();
        lines.add(new AccountingEntryLine(UUID.randomUUID(), journalEntry.id(), AccountingAccountCode.SALES_REVENUE, AccountingEntryType.CREDIT, revenueAmount, "Revenue recognition", now));
        if (invoice.amountTva() != null && invoice.amountTva().compareTo(BigDecimal.ZERO) > 0) {
            lines.add(new AccountingEntryLine(UUID.randomUUID(), journalEntry.id(), AccountingAccountCode.VAT_PAYABLE, AccountingEntryType.CREDIT, invoice.amountTva(), "VAT payable", now));
        }
        return lines;
    }
}
