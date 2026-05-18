package com.toltect.hotelplatform.intelligence.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "guest_segment")
public class GuestSegmentJpaEntity {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "guest_id", nullable = false, unique = true, columnDefinition = "uuid")
    private UUID guestId;

    @Column(name = "segment", nullable = false, length = 50)
    private String segment;

    @Column(name = "rfm_score", nullable = false)
    private int rfmScore;

    @Column(name = "recency_score", nullable = false)
    private int recencyScore;

    @Column(name = "frequency_score", nullable = false)
    private int frequencyScore;

    @Column(name = "monetary_score", nullable = false)
    private int monetaryScore;

    @Column(name = "computed_at", nullable = false)
    private OffsetDateTime computedAt;

    @Column(name = "valid_until")
    private OffsetDateTime validUntil;

    @Column(name = "tenant_code", length = 50)
    private String tenantCode;

    public GuestSegmentJpaEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getGuestId() { return guestId; }
    public void setGuestId(UUID guestId) { this.guestId = guestId; }
    public String getSegment() { return segment; }
    public void setSegment(String segment) { this.segment = segment; }
    public int getRfmScore() { return rfmScore; }
    public void setRfmScore(int rfmScore) { this.rfmScore = rfmScore; }
    public int getRecencyScore() { return recencyScore; }
    public void setRecencyScore(int recencyScore) { this.recencyScore = recencyScore; }
    public int getFrequencyScore() { return frequencyScore; }
    public void setFrequencyScore(int frequencyScore) { this.frequencyScore = frequencyScore; }
    public int getMonetaryScore() { return monetaryScore; }
    public void setMonetaryScore(int monetaryScore) { this.monetaryScore = monetaryScore; }
    public OffsetDateTime getComputedAt() { return computedAt; }
    public void setComputedAt(OffsetDateTime computedAt) { this.computedAt = computedAt; }
    public OffsetDateTime getValidUntil() { return validUntil; }
    public void setValidUntil(OffsetDateTime validUntil) { this.validUntil = validUntil; }
    public String getTenantCode() { return tenantCode; }
    public void setTenantCode(String tenantCode) { this.tenantCode = tenantCode; }
}
