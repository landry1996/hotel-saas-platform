package com.toltect.hotelplatform.serviceops.infrastructure.persistence.entity;

import com.toltect.hotelplatform.serviceops.domain.model.ServiceRequestStatus;
import com.toltect.hotelplatform.serviceops.domain.model.ServiceRequestType;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "service_request")
public class ServiceRequestJpaEntity {
    @Id private UUID id;
    @Column(name = "guest_id", nullable = false) private UUID guestId;
    @Column(name = "room_number", nullable = false) private String roomNumber;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private ServiceRequestType type;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private ServiceRequestStatus status;
    private String notes;
    @Column(name = "assigned_staff_id") private UUID assignedStaffId;
    @Column(name = "requested_at", nullable = false) private OffsetDateTime requestedAt;
    @Column(name = "resolved_at") private OffsetDateTime resolvedAt;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private OffsetDateTime updatedAt;

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getGuestId() { return guestId; } public void setGuestId(UUID guestId) { this.guestId = guestId; }
    public String getRoomNumber() { return roomNumber; } public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public ServiceRequestType getType() { return type; } public void setType(ServiceRequestType type) { this.type = type; }
    public ServiceRequestStatus getStatus() { return status; } public void setStatus(ServiceRequestStatus status) { this.status = status; }
    public String getNotes() { return notes; } public void setNotes(String notes) { this.notes = notes; }
    public UUID getAssignedStaffId() { return assignedStaffId; } public void setAssignedStaffId(UUID assignedStaffId) { this.assignedStaffId = assignedStaffId; }
    public OffsetDateTime getRequestedAt() { return requestedAt; } public void setRequestedAt(OffsetDateTime requestedAt) { this.requestedAt = requestedAt; }
    public OffsetDateTime getResolvedAt() { return resolvedAt; } public void setResolvedAt(OffsetDateTime resolvedAt) { this.resolvedAt = resolvedAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
