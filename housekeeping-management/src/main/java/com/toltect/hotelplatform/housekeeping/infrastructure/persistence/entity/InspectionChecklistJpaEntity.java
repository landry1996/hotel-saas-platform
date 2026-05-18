package com.toltect.hotelplatform.housekeeping.infrastructure.persistence.entity;

import com.toltect.hotelplatform.housekeeping.domain.model.InspectionStatus;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "inspection_checklist", indexes = {
        @Index(name = "idx_ic_task", columnList = "task_id")
})
public class InspectionChecklistJpaEntity {

    @Id private UUID id;
    @Column(name = "task_id", nullable = false) private UUID taskId;
    @Column(name = "inspector_id", nullable = false) private UUID inspectorId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "inspection_checklist_item",
            joinColumns = @JoinColumn(name = "checklist_id"))
    private List<ChecklistItemEmbeddable> items = new ArrayList<>();

    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private InspectionStatus status;
    @Column(name = "completed_at") private OffsetDateTime completedAt;
    @Column(length = 1000) private String remarks;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getTaskId() { return taskId; } public void setTaskId(UUID v) { this.taskId = v; }
    public UUID getInspectorId() { return inspectorId; } public void setInspectorId(UUID v) { this.inspectorId = v; }
    public List<ChecklistItemEmbeddable> getItems() { return items; } public void setItems(List<ChecklistItemEmbeddable> v) { this.items = v; }
    public InspectionStatus getStatus() { return status; } public void setStatus(InspectionStatus v) { this.status = v; }
    public OffsetDateTime getCompletedAt() { return completedAt; } public void setCompletedAt(OffsetDateTime v) { this.completedAt = v; }
    public String getRemarks() { return remarks; } public void setRemarks(String v) { this.remarks = v; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime v) { this.createdAt = v; }
}
