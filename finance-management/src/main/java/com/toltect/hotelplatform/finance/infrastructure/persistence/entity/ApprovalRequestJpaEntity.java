package com.toltect.hotelplatform.finance.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "approval_request")
public class ApprovalRequestJpaEntity {
    @Id private UUID id;
    @Column(name = "tenant_id", nullable = false) private UUID tenantId;
    @Column(name = "action_type", nullable = false) private String actionType;
    @Column(name = "resource_type", nullable = false) private String resourceType;
    @Column(name = "resource_id", nullable = false) private String resourceId;
    @Column(name = "payload_json", length = 4000) private String payloadJson;
    @Column(name = "requested_by", nullable = false) private UUID requestedBy;
    @Column(name = "approver_id") private UUID approverId;
    @Column(nullable = false) private String status;
    @Column(name = "requested_at", nullable = false) private Instant requestedAt;
    @Column(name = "decided_at") private Instant decidedAt;
    @Column(name = "decision_note") private String decisionNote;
    @Version private Long version;
    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public String getActionType() { return actionType; } public void setActionType(String actionType) { this.actionType = actionType; }
    public String getResourceType() { return resourceType; } public void setResourceType(String resourceType) { this.resourceType = resourceType; }
    public String getResourceId() { return resourceId; } public void setResourceId(String resourceId) { this.resourceId = resourceId; }
    public String getPayloadJson() { return payloadJson; } public void setPayloadJson(String payloadJson) { this.payloadJson = payloadJson; }
    public UUID getRequestedBy() { return requestedBy; } public void setRequestedBy(UUID requestedBy) { this.requestedBy = requestedBy; }
    public UUID getApproverId() { return approverId; } public void setApproverId(UUID approverId) { this.approverId = approverId; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public Instant getRequestedAt() { return requestedAt; } public void setRequestedAt(Instant requestedAt) { this.requestedAt = requestedAt; }
    public Instant getDecidedAt() { return decidedAt; } public void setDecidedAt(Instant decidedAt) { this.decidedAt = decidedAt; }
    public String getDecisionNote() { return decisionNote; } public void setDecisionNote(String decisionNote) { this.decisionNote = decisionNote; }
    public Long getVersion() { return version; } public void setVersion(Long version) { this.version = version; }
}
