package com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "platform_audit_log", schema = "platform",
        indexes = {
                @Index(name = "idx_platform_audit_log_actor",    columnList = "actor_user_id"),
                @Index(name = "idx_platform_audit_log_tenant",   columnList = "target_tenant_id"),
                @Index(name = "idx_platform_audit_log_occurred", columnList = "occurred_at DESC"),
                @Index(name = "idx_platform_audit_log_type",     columnList = "event_type")
        })
public class PlatformAuditLogJpaEntity {

    @Id
    private UUID id;

    @Column(name = "event_type", nullable = false, length = 80)
    private String eventType;

    @Column(name = "actor_user_id", nullable = false)
    private UUID actorUserId;

    @Column(name = "actor_email", nullable = false, length = 180)
    private String actorEmail;

    @Column(name = "target_tenant_id")
    private UUID targetTenantId;

    @Column(name = "target_user_id")
    private UUID targetUserId;

    @Column(name = "details_json", columnDefinition = "text")
    private String detailsJson;

    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "occurred_at", nullable = false)
    private OffsetDateTime occurredAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public UUID getActorUserId() { return actorUserId; }
    public void setActorUserId(UUID actorUserId) { this.actorUserId = actorUserId; }
    public String getActorEmail() { return actorEmail; }
    public void setActorEmail(String actorEmail) { this.actorEmail = actorEmail; }
    public UUID getTargetTenantId() { return targetTenantId; }
    public void setTargetTenantId(UUID targetTenantId) { this.targetTenantId = targetTenantId; }
    public UUID getTargetUserId() { return targetUserId; }
    public void setTargetUserId(UUID targetUserId) { this.targetUserId = targetUserId; }
    public String getDetailsJson() { return detailsJson; }
    public void setDetailsJson(String detailsJson) { this.detailsJson = detailsJson; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
    public OffsetDateTime getOccurredAt() { return occurredAt; }
    public void setOccurredAt(OffsetDateTime occurredAt) { this.occurredAt = occurredAt; }
}
