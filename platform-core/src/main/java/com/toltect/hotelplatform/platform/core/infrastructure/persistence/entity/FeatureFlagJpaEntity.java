package com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity;

import com.toltect.hotelplatform.platform.core.domain.model.PlanFeature;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "tenant_feature_flag", schema = "platform",
        uniqueConstraints = @UniqueConstraint(name = "uk_tenant_feature_flag", columnNames = {"tenant_id", "feature_key"}))
public class FeatureFlagJpaEntity extends PlatformAuditableEntity {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Enumerated(EnumType.STRING)
    @Column(name = "feature_key", nullable = false, length = 80)
    private PlanFeature featureKey;

    @Column(nullable = false)
    private boolean enabled;

    @Column(name = "override_reason", length = 255)
    private String overrideReason;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public PlanFeature getFeatureKey() { return featureKey; }
    public void setFeatureKey(PlanFeature featureKey) { this.featureKey = featureKey; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getOverrideReason() { return overrideReason; }
    public void setOverrideReason(String overrideReason) { this.overrideReason = overrideReason; }
}
