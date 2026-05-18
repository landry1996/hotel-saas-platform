package com.toltect.hotelplatform.housekeeping.infrastructure.persistence.entity;

import com.toltect.hotelplatform.housekeeping.domain.model.TaskPriority;
import com.toltect.hotelplatform.housekeeping.domain.model.TaskStatus;
import com.toltect.hotelplatform.housekeeping.domain.model.TaskType;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "housekeeping_task", indexes = {
        @Index(name = "idx_ht_room_status", columnList = "room_id, status"),
        @Index(name = "idx_ht_staff", columnList = "assigned_staff_id")
})
public class HousekeepingTaskJpaEntity {

    @Id private UUID id;
    @Column(name = "room_id", nullable = false) private UUID roomId;
    @Enumerated(EnumType.STRING) @Column(name = "task_type", nullable = false, length = 20) private TaskType type;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private TaskPriority priority;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private TaskStatus status;
    @Column(name = "assigned_staff_id") private UUID assignedStaffId;
    @Column(name = "scheduled_at") private LocalDateTime scheduledAt;
    @Column(name = "started_at") private OffsetDateTime startedAt;
    @Column(name = "completed_at") private OffsetDateTime completedAt;
    @Column(length = 1000) private String notes;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private OffsetDateTime updatedAt;

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getRoomId() { return roomId; } public void setRoomId(UUID v) { this.roomId = v; }
    public TaskType getType() { return type; } public void setType(TaskType v) { this.type = v; }
    public TaskPriority getPriority() { return priority; } public void setPriority(TaskPriority v) { this.priority = v; }
    public TaskStatus getStatus() { return status; } public void setStatus(TaskStatus v) { this.status = v; }
    public UUID getAssignedStaffId() { return assignedStaffId; } public void setAssignedStaffId(UUID v) { this.assignedStaffId = v; }
    public LocalDateTime getScheduledAt() { return scheduledAt; } public void setScheduledAt(LocalDateTime v) { this.scheduledAt = v; }
    public OffsetDateTime getStartedAt() { return startedAt; } public void setStartedAt(OffsetDateTime v) { this.startedAt = v; }
    public OffsetDateTime getCompletedAt() { return completedAt; } public void setCompletedAt(OffsetDateTime v) { this.completedAt = v; }
    public String getNotes() { return notes; } public void setNotes(String v) { this.notes = v; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime v) { this.createdAt = v; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(OffsetDateTime v) { this.updatedAt = v; }
}
