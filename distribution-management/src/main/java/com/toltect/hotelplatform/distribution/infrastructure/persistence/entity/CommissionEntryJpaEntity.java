package com.toltect.hotelplatform.distribution.infrastructure.persistence.entity;

import com.toltect.hotelplatform.distribution.domain.model.CommissionStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "commission_entry")
public class CommissionEntryJpaEntity {

    @Id private UUID id;
    @Column(name = "channel_id", nullable = false) private UUID channelId;
    @Column(name = "external_ref", nullable = false) private String externalRef;
    @Column(name = "base_amount", nullable = false, precision = 12, scale = 2) private BigDecimal baseAmount;
    @Column(name = "commission_rate", nullable = false, precision = 5, scale = 4) private BigDecimal commissionRate;
    @Column(name = "commission_amount", nullable = false, precision = 12, scale = 2) private BigDecimal commissionAmount;
    @Column(nullable = false, length = 3) private String currency;
    @Column(name = "billing_period", nullable = false, length = 7) private String billingPeriod;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private CommissionStatus status;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private OffsetDateTime updatedAt;

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getChannelId() { return channelId; } public void setChannelId(UUID channelId) { this.channelId = channelId; }
    public String getExternalRef() { return externalRef; } public void setExternalRef(String externalRef) { this.externalRef = externalRef; }
    public BigDecimal getBaseAmount() { return baseAmount; } public void setBaseAmount(BigDecimal baseAmount) { this.baseAmount = baseAmount; }
    public BigDecimal getCommissionRate() { return commissionRate; } public void setCommissionRate(BigDecimal commissionRate) { this.commissionRate = commissionRate; }
    public BigDecimal getCommissionAmount() { return commissionAmount; } public void setCommissionAmount(BigDecimal commissionAmount) { this.commissionAmount = commissionAmount; }
    public String getCurrency() { return currency; } public void setCurrency(String currency) { this.currency = currency; }
    public String getBillingPeriod() { return billingPeriod; } public void setBillingPeriod(String billingPeriod) { this.billingPeriod = billingPeriod; }
    public CommissionStatus getStatus() { return status; } public void setStatus(CommissionStatus status) { this.status = status; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
