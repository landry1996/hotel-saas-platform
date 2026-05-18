package com.toltect.hotelplatform.property.infrastructure.persistence.entity;

import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.PlatformAuditableEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "property_loyalty_policy", schema = "platform")
public class PropertyLoyaltyPolicyJpaEntity extends PlatformAuditableEntity {

    @Id
    private UUID id;

    @Column(name = "group_id", nullable = false)
    private UUID groupId;

    @Column(name = "policy_type", nullable = false, length = 40)
    private String policyType;

    @Column(name = "earn_multiplier", nullable = false, precision = 6, scale = 4)
    private BigDecimal earnMultiplier;

    @Column(name = "redeem_multiplier", nullable = false, precision = 6, scale = 4)
    private BigDecimal redeemMultiplier;

    @Column(name = "effective_from", nullable = false)
    private OffsetDateTime effectiveFrom;

    @Column(name = "effective_to")
    private OffsetDateTime effectiveTo;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getGroupId() { return groupId; }
    public void setGroupId(UUID groupId) { this.groupId = groupId; }
    public String getPolicyType() { return policyType; }
    public void setPolicyType(String policyType) { this.policyType = policyType; }
    public BigDecimal getEarnMultiplier() { return earnMultiplier; }
    public void setEarnMultiplier(BigDecimal earnMultiplier) { this.earnMultiplier = earnMultiplier; }
    public BigDecimal getRedeemMultiplier() { return redeemMultiplier; }
    public void setRedeemMultiplier(BigDecimal redeemMultiplier) { this.redeemMultiplier = redeemMultiplier; }
    public OffsetDateTime getEffectiveFrom() { return effectiveFrom; }
    public void setEffectiveFrom(OffsetDateTime effectiveFrom) { this.effectiveFrom = effectiveFrom; }
    public OffsetDateTime getEffectiveTo() { return effectiveTo; }
    public void setEffectiveTo(OffsetDateTime effectiveTo) { this.effectiveTo = effectiveTo; }
}
