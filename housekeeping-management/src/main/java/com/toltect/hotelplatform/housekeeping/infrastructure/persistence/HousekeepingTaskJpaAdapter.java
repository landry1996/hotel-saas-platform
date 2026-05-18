package com.toltect.hotelplatform.housekeeping.infrastructure.persistence;

import com.toltect.hotelplatform.housekeeping.domain.model.HousekeepingTask;
import com.toltect.hotelplatform.housekeeping.domain.model.TaskStatus;
import com.toltect.hotelplatform.housekeeping.domain.port.out.LoadHousekeepingTaskPort;
import com.toltect.hotelplatform.housekeeping.domain.port.out.SaveHousekeepingTaskPort;
import com.toltect.hotelplatform.housekeeping.infrastructure.persistence.entity.HousekeepingTaskJpaEntity;
import com.toltect.hotelplatform.housekeeping.infrastructure.persistence.repository.HousekeepingTaskJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class HousekeepingTaskJpaAdapter implements SaveHousekeepingTaskPort, LoadHousekeepingTaskPort {

    private final HousekeepingTaskJpaRepository repo;

    public HousekeepingTaskJpaAdapter(HousekeepingTaskJpaRepository repo) { this.repo = repo; }

    @Override
    public HousekeepingTask save(HousekeepingTask t) { return toDomain(repo.save(toEntity(t))); }

    @Override
    public Optional<HousekeepingTask> loadById(UUID id) { return repo.findById(id).map(this::toDomain); }

    @Override
    public List<HousekeepingTask> loadByRoomId(UUID roomId) {
        return repo.findByRoomId(roomId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<HousekeepingTask> loadByAssignedStaffId(UUID staffId) {
        return repo.findByAssignedStaffId(staffId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<HousekeepingTask> loadByStatus(TaskStatus status) {
        return repo.findByStatus(status).stream().map(this::toDomain).toList();
    }

    private HousekeepingTask toDomain(HousekeepingTaskJpaEntity e) {
        return new HousekeepingTask(e.getId(), e.getRoomId(), e.getType(), e.getPriority(),
                e.getStatus(), e.getAssignedStaffId(), e.getScheduledAt(),
                e.getStartedAt(), e.getCompletedAt(), e.getNotes(),
                e.getCreatedAt(), e.getUpdatedAt());
    }

    private HousekeepingTaskJpaEntity toEntity(HousekeepingTask t) {
        HousekeepingTaskJpaEntity e = new HousekeepingTaskJpaEntity();
        e.setId(t.id()); e.setRoomId(t.roomId()); e.setType(t.type());
        e.setPriority(t.priority()); e.setStatus(t.status());
        e.setAssignedStaffId(t.assignedStaffId()); e.setScheduledAt(t.scheduledAt());
        e.setStartedAt(t.startedAt()); e.setCompletedAt(t.completedAt());
        e.setNotes(t.notes()); e.setCreatedAt(t.createdAt()); e.setUpdatedAt(t.updatedAt());
        return e;
    }
}
