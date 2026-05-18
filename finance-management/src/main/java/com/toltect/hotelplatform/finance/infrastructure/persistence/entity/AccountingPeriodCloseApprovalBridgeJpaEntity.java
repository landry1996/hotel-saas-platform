package com.toltect.hotelplatform.finance.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "accounting_period_close_approval_bridge")
public class AccountingPeriodCloseApprovalBridgeJpaEntity {
    @Id private UUID id;
    @Column(name = "close_job_id", nullable = false, unique = true) private UUID closeJobId;
    @Column(name = "approval_request_id", nullable = false, unique = true) private UUID approvalRequestId;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @jakarta.persistence.Version private Long version;
    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getCloseJobId() { return closeJobId; } public void setCloseJobId(UUID closeJobId) { this.closeJobId = closeJobId; }
    public UUID getApprovalRequestId() { return approvalRequestId; } public void setApprovalRequestId(UUID approvalRequestId) { this.approvalRequestId = approvalRequestId; }
    public Instant getCreatedAt() { return createdAt; } public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Long getVersion() { return version; } public void setVersion(Long version) { this.version = version; }
}
