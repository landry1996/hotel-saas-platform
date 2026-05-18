package com.toltect.hotelplatform.identity.access.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "resource_permission_grant", schema = "platform")
public class ResourcePermissionGrantJpaEntity {
    @Id private UUID id;
    @Column(name = "tenant_id", nullable = false) private UUID tenantId;
    @Column(name = "user_id", nullable = false) private UUID userId;
    @Column(nullable = false) private String module;
    @Column(nullable = false) private String action;
    @Column(name = "resource_type", nullable = false) private String resourceType;
    @Column(name = "resource_id", nullable = false) private String resourceId;
    @Column(nullable = false) private boolean active;
    @Column(name = "granted_at", nullable = false) private Instant grantedAt;
    @Column(name = "granted_by", nullable = false) private UUID grantedBy;
    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public UUID getUserId() { return userId; } public void setUserId(UUID userId) { this.userId = userId; }
    public String getModule() { return module; } public void setModule(String module) { this.module = module; }
    public String getAction() { return action; } public void setAction(String action) { this.action = action; }
    public String getResourceType() { return resourceType; } public void setResourceType(String resourceType) { this.resourceType = resourceType; }
    public String getResourceId() { return resourceId; } public void setResourceId(String resourceId) { this.resourceId = resourceId; }
    public boolean isActive() { return active; } public void setActive(boolean active) { this.active = active; }
    public Instant getGrantedAt() { return grantedAt; } public void setGrantedAt(Instant grantedAt) { this.grantedAt = grantedAt; }
    public UUID getGrantedBy() { return grantedBy; } public void setGrantedBy(UUID grantedBy) { this.grantedBy = grantedBy; }
}
