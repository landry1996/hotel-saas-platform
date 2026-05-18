package com.toltect.hotelplatform.distribution.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "channel_rate_plan")
public class ChannelRatePlanJpaEntity {
    @Id private UUID id;
    @Column(name = "channel_id", nullable = false) private UUID channelId;
    @Column(nullable = false) private String name;
    @Column(name = "room_type_id", nullable = false) private UUID roomTypeId;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal rate;
    @Column(nullable = false, length = 3) private String currency;
    @Column(name = "commission_rate", nullable = false, precision = 5, scale = 4) private BigDecimal commissionRate;
    @Column(nullable = false) private boolean active;
    @Column(name = "valid_from", nullable = false) private OffsetDateTime validFrom;
    @Column(name = "valid_to", nullable = false) private OffsetDateTime validTo;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private OffsetDateTime updatedAt;

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getChannelId() { return channelId; } public void setChannelId(UUID channelId) { this.channelId = channelId; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public UUID getRoomTypeId() { return roomTypeId; } public void setRoomTypeId(UUID roomTypeId) { this.roomTypeId = roomTypeId; }
    public BigDecimal getRate() { return rate; } public void setRate(BigDecimal rate) { this.rate = rate; }
    public String getCurrency() { return currency; } public void setCurrency(String currency) { this.currency = currency; }
    public BigDecimal getCommissionRate() { return commissionRate; } public void setCommissionRate(BigDecimal commissionRate) { this.commissionRate = commissionRate; }
    public boolean isActive() { return active; } public void setActive(boolean active) { this.active = active; }
    public OffsetDateTime getValidFrom() { return validFrom; } public void setValidFrom(OffsetDateTime validFrom) { this.validFrom = validFrom; }
    public OffsetDateTime getValidTo() { return validTo; } public void setValidTo(OffsetDateTime validTo) { this.validTo = validTo; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
