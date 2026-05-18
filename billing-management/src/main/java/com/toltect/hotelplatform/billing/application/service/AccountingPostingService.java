package com.toltect.hotelplatform.billing.application.service;

import com.toltect.hotelplatform.billing.domain.model.*;
import com.toltect.hotelplatform.billing.domain.port.out.SaveAccountingEntryLinePort;
import com.toltect.hotelplatform.billing.domain.port.out.SaveAccountingJournalPort;
import com.toltect.hotelplatform.billing.domain.strategy.DoubleEntryPostingStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class AccountingPostingService {
    private final SaveAccountingJournalPort saveAccountingJournalPort;
    private final SaveAccountingEntryLinePort saveAccountingEntryLinePort;
    private final List<DoubleEntryPostingStrategy> postingStrategies;

    public void postInvoice(Invoice invoice) {
        post("SALES", invoice.invoiceNumber(), "Invoice posting", invoice.amountTtc(), invoice.amountTtc(), invoice.currency(), invoice.id(), null, null, invoice);
    }

    public void postPayment(Payment payment) {
        post("CASH", payment.reference(), "Payment posting", payment.amount(), payment.amount(), payment.currency(), null, payment.id(), null, payment);
    }

    public void postRefund(Refund refund) {
        post("REFUND", refund.reference(), "Refund posting", refund.amount(), refund.amount(), refund.currency(), null, null, refund.id(), refund);
    }

    private void post(String journalCode, String reference, String description, BigDecimal totalDebit, BigDecimal totalCredit, String currency, UUID invoiceId, UUID paymentId, UUID refundId, Object source) {
        AccountingJournalEntry entry = saveAccountingJournalPort.saveJournal(new AccountingJournalEntry(UUID.randomUUID(), invoiceId, paymentId, refundId, journalCode, reference, description, totalDebit, totalCredit, currency, OffsetDateTime.now(), OffsetDateTime.now()));
        DoubleEntryPostingStrategy strategy = postingStrategies.stream().filter(it -> it.supports(source)).findFirst().orElseThrow();
        saveAccountingEntryLinePort.saveLines(strategy.buildLines(entry, source));
    }
}
