package com.toltect.hotelplatform.billing.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "accounting_journal_entry")
public class AccountingJournalEntryJpaEntity {
    @Id
    private UUID id;
    private UUID invoiceId;
    private UUID paymentId;
    private UUID refundId;
    @Column(nullable = false)
    private String journalCode;
    @Column(nullable = false)
    private String referenceValue;
    @Column(nullable = false)
    private String description;
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal totalDebit;
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal totalCredit;
    @Column(nullable = false, length = 3)
    private String currency;
    @Column(nullable = false)
    private OffsetDateTime postedAt;
    @Column(nullable = false)
    private OffsetDateTime createdAt;
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;} public UUID getInvoiceId(){return invoiceId;} public void setInvoiceId(UUID v){invoiceId=v;} public UUID getPaymentId(){return paymentId;} public void setPaymentId(UUID v){paymentId=v;} public UUID getRefundId(){return refundId;} public void setRefundId(UUID v){refundId=v;} public String getJournalCode(){return journalCode;} public void setJournalCode(String v){journalCode=v;} public String getReferenceValue(){return referenceValue;} public void setReferenceValue(String v){referenceValue=v;} public String getDescription(){return description;} public void setDescription(String v){description=v;} public BigDecimal getTotalDebit(){return totalDebit;} public void setTotalDebit(BigDecimal v){totalDebit=v;} public BigDecimal getTotalCredit(){return totalCredit;} public void setTotalCredit(BigDecimal v){totalCredit=v;} public String getCurrency(){return currency;} public void setCurrency(String v){currency=v;} public OffsetDateTime getPostedAt(){return postedAt;} public void setPostedAt(OffsetDateTime v){postedAt=v;} public OffsetDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(OffsetDateTime v){createdAt=v;}
}
