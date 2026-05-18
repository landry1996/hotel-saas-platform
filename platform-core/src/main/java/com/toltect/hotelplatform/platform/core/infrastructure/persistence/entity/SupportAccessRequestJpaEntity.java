package com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity;

import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessScope;
import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessStatus;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "support_access_request", schema = "platform")
public class SupportAccessRequestJpaEntity extends PlatformAuditableEntity {

    @Id
    private UUID id;

    @Column(name = "requester_user_id", nullable = false)
    private UUID requesterUserId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private TenantJpaEntity tenant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 60)
    private SupportAccessScope scope;

    @Column(nullable = false, columnDefinition = "text")
    private String justification;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SupportAccessStatus status;

    @Column(name = "is_read_only", nullable = false)
    private boolean readOnly;

    @Column(name = "sensitive_data_allowed", nullable = false)
    private boolean sensitiveDataAllowed;

    @Column(name = "approved_by_user_id")
    private UUID approvedByUserId;

    @Column(name = "rejected_by_user_id")
    private UUID rejectedByUserId;

    @Column(name = "expires_at")
    private OffsetDateTime expiresAt;

    @Column(name = "revoked_at")
    private OffsetDateTime revokedAt;

    @Column(name = "revoked_by_user_id")
    private UUID revokedByUserId;

    @Column(name = "reviewer_note", columnDefinition = "text")
    private String reviewerNote;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getRequesterUserId() { return requesterUserId; }
    public void setRequesterUserId(UUID requesterUserId) { this.requesterUserId = requesterUserId; }
    public TenantJpaEntity getTenant() { return tenant; }
    public void setTenant(TenantJpaEntity tenant) { this.tenant = tenant; }
    public SupportAccessScope getScope() { return scope; }
    public void setScope(SupportAccessScope scope) { this.scope = scope; }
    public String getJustification() { return justification; }
    public void setJustification(String justification) { this.justification = justification; }
    public SupportAccessStatus getStatus() { return status; }
    public void setStatus(SupportAccessStatus status) { this.status = status; }
    public boolean isReadOnly() { return readOnly; }
    public void setReadOnly(boolean readOnly) { this.readOnly = readOnly; }
    public boolean isSensitiveDataAllowed() { return sensitiveDataAllowed; }
    public void setSensitiveDataAllowed(boolean sensitiveDataAllowed) { this.sensitiveDataAllowed = sensitiveDataAllowed; }
    public UUID getApprovedByUserId() { return approvedByUserId; }
    public void setApprovedByUserId(UUID approvedByUserId) { this.approvedByUserId = approvedByUserId; }
    public UUID getRejectedByUserId() { return rejectedByUserId; }
    public void setRejectedByUserId(UUID rejectedByUserId) { this.rejectedByUserId = rejectedByUserId; }
    public OffsetDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(OffsetDateTime expiresAt) { this.expiresAt = expiresAt; }
    public OffsetDateTime getRevokedAt() { return revokedAt; }
    public void setRevokedAt(OffsetDateTime revokedAt) { this.revokedAt = revokedAt; }
    public UUID getRevokedByUserId() { return revokedByUserId; }
    public void setRevokedByUserId(UUID revokedByUserId) { this.revokedByUserId = revokedByUserId; }
    public String getReviewerNote() { return reviewerNote; }
    public void setReviewerNote(String reviewerNote) { this.reviewerNote = reviewerNote; }
}
