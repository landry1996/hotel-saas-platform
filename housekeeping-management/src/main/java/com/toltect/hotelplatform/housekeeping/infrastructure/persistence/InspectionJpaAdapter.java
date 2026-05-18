package com.toltect.hotelplatform.housekeeping.infrastructure.persistence;

import com.toltect.hotelplatform.housekeeping.domain.model.ChecklistItem;
import com.toltect.hotelplatform.housekeeping.domain.model.InspectionChecklist;
import com.toltect.hotelplatform.housekeeping.domain.port.out.LoadInspectionChecklistPort;
import com.toltect.hotelplatform.housekeeping.domain.port.out.SaveInspectionChecklistPort;
import com.toltect.hotelplatform.housekeeping.infrastructure.persistence.entity.ChecklistItemEmbeddable;
import com.toltect.hotelplatform.housekeeping.infrastructure.persistence.entity.InspectionChecklistJpaEntity;
import com.toltect.hotelplatform.housekeeping.infrastructure.persistence.repository.InspectionChecklistJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class InspectionJpaAdapter implements SaveInspectionChecklistPort, LoadInspectionChecklistPort {

    private final InspectionChecklistJpaRepository repo;

    public InspectionJpaAdapter(InspectionChecklistJpaRepository repo) { this.repo = repo; }

    @Override
    public InspectionChecklist save(InspectionChecklist c) { return toDomain(repo.save(toEntity(c))); }

    @Override
    public Optional<InspectionChecklist> loadByTaskId(UUID taskId) {
        return repo.findByTaskId(taskId).map(this::toDomain);
    }

    private InspectionChecklist toDomain(InspectionChecklistJpaEntity e) {
        List<ChecklistItem> items = e.getItems().stream()
                .map(i -> new ChecklistItem(i.getCode(), i.getDescription(), i.isPassed(), i.getNote()))
                .toList();
        return new InspectionChecklist(e.getId(), e.getTaskId(), e.getInspectorId(),
                items, e.getStatus(), e.getCompletedAt(), e.getRemarks(), e.getCreatedAt());
    }

    private InspectionChecklistJpaEntity toEntity(InspectionChecklist c) {
        InspectionChecklistJpaEntity e = new InspectionChecklistJpaEntity();
        e.setId(c.id()); e.setTaskId(c.taskId()); e.setInspectorId(c.inspectorId());
        e.setStatus(c.status()); e.setCompletedAt(c.completedAt());
        e.setRemarks(c.remarks()); e.setCreatedAt(c.createdAt());
        e.setItems(c.items().stream()
                .map(i -> {
                    ChecklistItemEmbeddable emb = new ChecklistItemEmbeddable();
                    emb.setCode(i.code());
                    emb.setDescription(i.description());
                    emb.setPassed(i.passed());
                    emb.setNote(i.note());
                    return emb;
                })
                .toList());
        return e;
    }
}
