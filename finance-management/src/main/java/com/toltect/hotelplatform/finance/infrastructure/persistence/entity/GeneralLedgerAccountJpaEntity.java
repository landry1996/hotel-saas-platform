package com.toltect.hotelplatform.finance.infrastructure.persistence.entity;

import com.toltect.hotelplatform.finance.domain.model.LedgerAccountType;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "general_ledger_account")
public class GeneralLedgerAccountJpaEntity {
    @Id
    private UUID id;
    @Column(nullable = false, unique = true)
    private String code;
    @Column(nullable = false)
    private String name;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LedgerAccountType type;
    @Column(nullable = false)
    private boolean reconcilable;
    @Column(nullable = false)
    private boolean active;
    @Column(nullable = false)
    private OffsetDateTime createdAt;
    @Column(nullable = false)
    private OffsetDateTime updatedAt;
    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public String getCode() { return code; } public void setCode(String code) { this.code = code; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public LedgerAccountType getType() { return type; } public void setType(LedgerAccountType type) { this.type = type; }
    public boolean isReconcilable() { return reconcilable; } public void setReconcilable(boolean reconcilable) { this.reconcilable = reconcilable; }
    public boolean isActive() { return active; } public void setActive(boolean active) { this.active = active; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
