package com.toltect.hotelplatform.billing.infrastructure.persistence.entity;

import com.toltect.hotelplatform.billing.domain.model.AccountingAccountCode;
import com.toltect.hotelplatform.billing.domain.model.AccountingEntryType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "accounting_entry_line")
public class AccountingEntryLineJpaEntity {
    @Id
    private UUID id;
    @Column(nullable = false)
    private UUID journalEntryId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountingAccountCode accountCode;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountingEntryType entryType;
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;
    private String description;
    @Column(nullable = false)
    private OffsetDateTime createdAt;
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;} public UUID getJournalEntryId(){return journalEntryId;} public void setJournalEntryId(UUID v){journalEntryId=v;} public AccountingAccountCode getAccountCode(){return accountCode;} public void setAccountCode(AccountingAccountCode v){accountCode=v;} public AccountingEntryType getEntryType(){return entryType;} public void setEntryType(AccountingEntryType v){entryType=v;} public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;} public String getDescription(){return description;} public void setDescription(String v){description=v;} public OffsetDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(OffsetDateTime v){createdAt=v;}
}
