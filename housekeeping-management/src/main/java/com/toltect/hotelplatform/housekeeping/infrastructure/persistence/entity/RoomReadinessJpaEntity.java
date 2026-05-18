package com.toltect.hotelplatform.housekeeping.infrastructure.persistence.entity;

import com.toltect.hotelplatform.housekeeping.domain.model.ReadinessStatus;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "room_readiness")
public class RoomReadinessJpaEntity {

    @Id @Column(name = "room_id") private UUID roomId;
    @Enumerated(EnumType.STRING) @Column(name = "readiness_status", nullable = false, length = 20) private ReadinessStatus status;
    @Column(name = "last_task_id") private UUID lastTaskId;
    @Column(name = "last_inspection_id") private UUID lastInspectionId;
    @Column(name = "blocked_reason", length = 500) private String blockedReason;
    @Column(name = "updated_at", nullable = false) private OffsetDateTime updatedAt;

    public UUID getRoomId() { return roomId; } public void setRoomId(UUID v) { this.roomId = v; }
    public ReadinessStatus getStatus() { return status; } public void setStatus(ReadinessStatus v) { this.status = v; }
    public UUID getLastTaskId() { return lastTaskId; } public void setLastTaskId(UUID v) { this.lastTaskId = v; }
    public UUID getLastInspectionId() { return lastInspectionId; } public void setLastInspectionId(UUID v) { this.lastInspectionId = v; }
    public String getBlockedReason() { return blockedReason; } public void setBlockedReason(String v) { this.blockedReason = v; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(OffsetDateTime v) { this.updatedAt = v; }
}
