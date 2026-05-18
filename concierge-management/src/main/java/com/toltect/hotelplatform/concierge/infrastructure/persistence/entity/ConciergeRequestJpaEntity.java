package com.toltect.hotelplatform.concierge.infrastructure.persistence.entity;

import com.toltect.hotelplatform.concierge.domain.model.ConciergeRequestStatus;
import com.toltect.hotelplatform.concierge.domain.model.ConciergeRequestType;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "concierge_request")
public class ConciergeRequestJpaEntity {
    @Id private UUID id;
    @Column(name = "guest_id", nullable = false) private UUID guestId;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private ConciergeRequestType type;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private ConciergeRequestStatus status;
    @Column(nullable = false, length = 1000) private String details;
    @Column(name = "assigned_staff_id") private UUID assignedStaffId;
    private String resolution;
    @Column(name = "requested_at", nullable = false) private OffsetDateTime requestedAt;
    @Column(name = "completed_at") private OffsetDateTime completedAt;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private OffsetDateTime updatedAt;

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getGuestId() { return guestId; } public void setGuestId(UUID guestId) { this.guestId = guestId; }
    public ConciergeRequestType getType() { return type; } public void setType(ConciergeRequestType type) { this.type = type; }
    public ConciergeRequestStatus getStatus() { return status; } public void setStatus(ConciergeRequestStatus status) { this.status = status; }
    public String getDetails() { return details; } public void setDetails(String details) { this.details = details; }
    public UUID getAssignedStaffId() { return assignedStaffId; } public void setAssignedStaffId(UUID assignedStaffId) { this.assignedStaffId = assignedStaffId; }
    public String getResolution() { return resolution; } public void setResolution(String resolution) { this.resolution = resolution; }
    public OffsetDateTime getRequestedAt() { return requestedAt; } public void setRequestedAt(OffsetDateTime requestedAt) { this.requestedAt = requestedAt; }
    public OffsetDateTime getCompletedAt() { return completedAt; } public void setCompletedAt(OffsetDateTime completedAt) { this.completedAt = completedAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
