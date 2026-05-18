package com.toltect.hotelplatform.billing.infrastructure.persistence;

import com.toltect.hotelplatform.billing.domain.model.*;
import com.toltect.hotelplatform.billing.infrastructure.persistence.entity.*;

public final class AccountingPersistenceMapper {
    private AccountingPersistenceMapper() {}

    public static AccountingJournalEntry toDomain(AccountingJournalEntryJpaEntity entity) {
        return new AccountingJournalEntry(entity.getId(), entity.getInvoiceId(), entity.getPaymentId(), entity.getRefundId(), entity.getJournalCode(),
                entity.getReferenceValue(), entity.getDescription(), entity.getTotalDebit(), entity.getTotalCredit(), entity.getCurrency(), entity.getPostedAt(), entity.getCreatedAt());
    }

    public static AccountingJournalEntryJpaEntity toEntity(AccountingJournalEntry entry) {
        AccountingJournalEntryJpaEntity entity = new AccountingJournalEntryJpaEntity();
        entity.setId(entry.id()); entity.setInvoiceId(entry.invoiceId()); entity.setPaymentId(entry.paymentId()); entity.setRefundId(entry.refundId());
        entity.setJournalCode(entry.journalCode()); entity.setReferenceValue(entry.reference()); entity.setDescription(entry.description());
        entity.setTotalDebit(entry.totalDebit()); entity.setTotalCredit(entry.totalCredit()); entity.setCurrency(entry.currency()); entity.setPostedAt(entry.postedAt()); entity.setCreatedAt(entry.createdAt());
        return entity;
    }

    public static AccountingEntryLineJpaEntity toEntity(AccountingEntryLine line) {
        AccountingEntryLineJpaEntity entity = new AccountingEntryLineJpaEntity();
        entity.setId(line.id()); entity.setJournalEntryId(line.journalEntryId()); entity.setAccountCode(line.accountCode()); entity.setEntryType(line.entryType());
        entity.setAmount(line.amount()); entity.setDescription(line.description()); entity.setCreatedAt(line.createdAt()); return entity;
    }

    public static AccountingEntryLine toDomain(AccountingEntryLineJpaEntity entity) {
        return new AccountingEntryLine(entity.getId(), entity.getJournalEntryId(), entity.getAccountCode(), entity.getEntryType(), entity.getAmount(), entity.getDescription(), entity.getCreatedAt());
    }
}
