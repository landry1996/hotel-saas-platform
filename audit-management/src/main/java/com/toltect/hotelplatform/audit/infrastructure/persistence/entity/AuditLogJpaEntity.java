package com.toltect.hotelplatform.audit.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "audit_log")
public class AuditLogJpaEntity {
    @Id
    private UUID id;
    @Column(nullable = false)
    private OffsetDateTime actionAt;
    @Column(nullable = false)
    private String actorType;
    @Column(nullable = false)
    private String actorIdentifier;
    @Column(nullable = false)
    private String action;
    @Column(nullable = false)
    private String targetEntity;
    @Column(nullable = false)
    private String targetEntityIdentifier;
    private String beforeValue;
    private String afterValue;
    private String tenantCode;
    private String requestId;
    private String ipAddress;
    private String result;
    @Column(nullable = false)
    private OffsetDateTime createdAt;
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public OffsetDateTime getActionAt() { return actionAt; }
    public void setActionAt(OffsetDateTime actionAt) { this.actionAt = actionAt; }
    public String getActorType() { return actorType; }
    public void setActorType(String actorType) { this.actorType = actorType; }
    public String getActorIdentifier() { return actorIdentifier; }
    public void setActorIdentifier(String actorIdentifier) { this.actorIdentifier = actorIdentifier; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getTargetEntity() { return targetEntity; }
    public void setTargetEntity(String targetEntity) { this.targetEntity = targetEntity; }
    public String getTargetEntityIdentifier() { return targetEntityIdentifier; }
    public void setTargetEntityIdentifier(String targetEntityIdentifier) { this.targetEntityIdentifier = targetEntityIdentifier; }
    public String getBeforeValue() { return beforeValue; }
    public void setBeforeValue(String beforeValue) { this.beforeValue = beforeValue; }
    public String getAfterValue() { return afterValue; }
    public void setAfterValue(String afterValue) { this.afterValue = afterValue; }
    public String getTenantCode() { return tenantCode; }
    public void setTenantCode(String tenantCode) { this.tenantCode = tenantCode; }
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
