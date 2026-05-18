package com.toltect.hotelplatform.housekeeping.infrastructure.persistence.entity;

import com.toltect.hotelplatform.housekeeping.domain.model.MaintenancePriority;
import com.toltect.hotelplatform.housekeeping.domain.model.MaintenanceStatus;
import com.toltect.hotelplatform.housekeeping.domain.model.MaintenanceType;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "maintenance_request", indexes = {
        @Index(name = "idx_mr_room_status", columnList = "room_id, status"),
        @Index(name = "idx_mr_technician", columnList = "assigned_technician_id")
})
public class MaintenanceRequestJpaEntity {

    @Id private UUID id;
    @Column(name = "room_id", nullable = false) private UUID roomId;
    @Column(name = "reported_by_staff_id", nullable = false) private UUID reportedByStaffId;
    @Enumerated(EnumType.STRING) @Column(name = "maintenance_type", nullable = false, length = 20) private MaintenanceType type;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private MaintenancePriority priority;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private MaintenanceStatus status;
    @Column(nullable = false, length = 1000) private String description;
    @Column(name = "assigned_technician_id") private UUID assignedTechnicianId;
    @Column(name = "scheduled_at") private LocalDateTime scheduledAt;
    @Column(name = "resolved_at") private OffsetDateTime resolvedAt;
    @Column(length = 1000) private String resolution;
    @Column(name = "iot_alert_ref", length = 200) private String iotAlertRef;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private OffsetDateTime updatedAt;

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getRoomId() { return roomId; } public void setRoomId(UUID v) { this.roomId = v; }
    public UUID getReportedByStaffId() { return reportedByStaffId; } public void setReportedByStaffId(UUID v) { this.reportedByStaffId = v; }
    public MaintenanceType getType() { return type; } public void setType(MaintenanceType v) { this.type = v; }
    public MaintenancePriority getPriority() { return priority; } public void setPriority(MaintenancePriority v) { this.priority = v; }
    public MaintenanceStatus getStatus() { return status; } public void setStatus(MaintenanceStatus v) { this.status = v; }
    public String getDescription() { return description; } public void setDescription(String v) { this.description = v; }
    public UUID getAssignedTechnicianId() { return assignedTechnicianId; } public void setAssignedTechnicianId(UUID v) { this.assignedTechnicianId = v; }
    public LocalDateTime getScheduledAt() { return scheduledAt; } public void setScheduledAt(LocalDateTime v) { this.scheduledAt = v; }
    public OffsetDateTime getResolvedAt() { return resolvedAt; } public void setResolvedAt(OffsetDateTime v) { this.resolvedAt = v; }
    public String getResolution() { return resolution; } public void setResolution(String v) { this.resolution = v; }
    public String getIotAlertRef() { return iotAlertRef; } public void setIotAlertRef(String v) { this.iotAlertRef = v; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime v) { this.createdAt = v; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(OffsetDateTime v) { this.updatedAt = v; }
}
