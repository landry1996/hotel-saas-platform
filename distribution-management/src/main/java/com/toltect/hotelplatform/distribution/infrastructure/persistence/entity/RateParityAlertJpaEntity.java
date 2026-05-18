package com.toltect.hotelplatform.distribution.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "rate_parity_alert")
public class RateParityAlertJpaEntity {

    @Id private UUID id;
    @Column(name = "channel_id", nullable = false) private UUID channelId;
    @Column(name = "room_type_id", nullable = false) private UUID roomTypeId;
    @Column(nullable = false) private LocalDate date;
    @Column(name = "channel_rate", nullable = false, precision = 10, scale = 2) private BigDecimal channelRate;
    @Column(name = "reference_rate", nullable = false, precision = 10, scale = 2) private BigDecimal referenceRate;
    @Column(nullable = false, length = 3) private String currency;
    @Column(name = "deviation_percent", nullable = false, precision = 6, scale = 2) private BigDecimal deviationPercent;
    @Column(name = "alerted_at", nullable = false) private OffsetDateTime alertedAt;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getChannelId() { return channelId; } public void setChannelId(UUID channelId) { this.channelId = channelId; }
    public UUID getRoomTypeId() { return roomTypeId; } public void setRoomTypeId(UUID roomTypeId) { this.roomTypeId = roomTypeId; }
    public LocalDate getDate() { return date; } public void setDate(LocalDate date) { this.date = date; }
    public BigDecimal getChannelRate() { return channelRate; } public void setChannelRate(BigDecimal channelRate) { this.channelRate = channelRate; }
    public BigDecimal getReferenceRate() { return referenceRate; } public void setReferenceRate(BigDecimal referenceRate) { this.referenceRate = referenceRate; }
    public String getCurrency() { return currency; } public void setCurrency(String currency) { this.currency = currency; }
    public BigDecimal getDeviationPercent() { return deviationPercent; } public void setDeviationPercent(BigDecimal deviationPercent) { this.deviationPercent = deviationPercent; }
    public OffsetDateTime getAlertedAt() { return alertedAt; } public void setAlertedAt(OffsetDateTime alertedAt) { this.alertedAt = alertedAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
