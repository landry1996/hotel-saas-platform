package com.toltect.hotelplatform.pricing.infrastructure.persistence.entity;

import com.toltect.hotelplatform.pricing.domain.model.PricingRuleType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "pricing_rule")
public class PricingRuleJpaEntity {
    @Id private UUID id;
    @Column(name = "room_type_id", nullable = false) private UUID roomTypeId;
    @Column(nullable = false) private String name;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private PricingRuleType type;
    @Column(name = "base_rate", nullable = false, precision = 19, scale = 4) private BigDecimal baseRate;
    @Column(precision = 19, scale = 4) private BigDecimal modifier;
    @Column(name = "valid_from", nullable = false) private LocalDate validFrom;
    @Column(name = "valid_to", nullable = false) private LocalDate validTo;
    @Column(nullable = false) private boolean active;
    @Column(nullable = false) private OffsetDateTime createdAt;
    @Column(nullable = false) private OffsetDateTime updatedAt;

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getRoomTypeId() { return roomTypeId; } public void setRoomTypeId(UUID roomTypeId) { this.roomTypeId = roomTypeId; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public PricingRuleType getType() { return type; } public void setType(PricingRuleType type) { this.type = type; }
    public BigDecimal getBaseRate() { return baseRate; } public void setBaseRate(BigDecimal baseRate) { this.baseRate = baseRate; }
    public BigDecimal getModifier() { return modifier; } public void setModifier(BigDecimal modifier) { this.modifier = modifier; }
    public LocalDate getValidFrom() { return validFrom; } public void setValidFrom(LocalDate validFrom) { this.validFrom = validFrom; }
    public LocalDate getValidTo() { return validTo; } public void setValidTo(LocalDate validTo) { this.validTo = validTo; }
    public boolean isActive() { return active; } public void setActive(boolean active) { this.active = active; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
