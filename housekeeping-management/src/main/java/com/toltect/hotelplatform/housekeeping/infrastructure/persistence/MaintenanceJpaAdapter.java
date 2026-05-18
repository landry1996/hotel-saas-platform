package com.toltect.hotelplatform.housekeeping.infrastructure.persistence;

import com.toltect.hotelplatform.housekeeping.domain.model.MaintenanceRequest;
import com.toltect.hotelplatform.housekeeping.domain.model.MaintenanceStatus;
import com.toltect.hotelplatform.housekeeping.domain.port.out.LoadMaintenanceRequestPort;
import com.toltect.hotelplatform.housekeeping.domain.port.out.SaveMaintenanceRequestPort;
import com.toltect.hotelplatform.housekeeping.infrastructure.persistence.entity.MaintenanceRequestJpaEntity;
import com.toltect.hotelplatform.housekeeping.infrastructure.persistence.repository.MaintenanceRequestJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class MaintenanceJpaAdapter implements SaveMaintenanceRequestPort, LoadMaintenanceRequestPort {

    private final MaintenanceRequestJpaRepository repo;

    public MaintenanceJpaAdapter(MaintenanceRequestJpaRepository repo) { this.repo = repo; }

    @Override
    public MaintenanceRequest save(MaintenanceRequest r) { return toDomain(repo.save(toEntity(r))); }

    @Override
    public Optional<MaintenanceRequest> loadById(UUID id) { return repo.findById(id).map(this::toDomain); }

    @Override
    public List<MaintenanceRequest> loadByRoomId(UUID roomId) {
        return repo.findByRoomId(roomId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<MaintenanceRequest> loadByStatus(MaintenanceStatus status) {
        return repo.findByStatus(status).stream().map(this::toDomain).toList();
    }

    @Override
    public List<MaintenanceRequest> loadByAssignedTechnicianId(UUID technicianId) {
        return repo.findByAssignedTechnicianId(technicianId).stream().map(this::toDomain).toList();
    }

    private MaintenanceRequest toDomain(MaintenanceRequestJpaEntity e) {
        return new MaintenanceRequest(e.getId(), e.getRoomId(), e.getReportedByStaffId(),
                e.getType(), e.getPriority(), e.getStatus(), e.getDescription(),
                e.getAssignedTechnicianId(), e.getScheduledAt(), e.getResolvedAt(),
                e.getResolution(), e.getIotAlertRef(), e.getCreatedAt(), e.getUpdatedAt());
    }

    private MaintenanceRequestJpaEntity toEntity(MaintenanceRequest r) {
        MaintenanceRequestJpaEntity e = new MaintenanceRequestJpaEntity();
        e.setId(r.id()); e.setRoomId(r.roomId()); e.setReportedByStaffId(r.reportedByStaffId());
        e.setType(r.type()); e.setPriority(r.priority()); e.setStatus(r.status());
        e.setDescription(r.description()); e.setAssignedTechnicianId(r.assignedTechnicianId());
        e.setScheduledAt(r.scheduledAt()); e.setResolvedAt(r.resolvedAt());
        e.setResolution(r.resolution()); e.setIotAlertRef(r.iotAlertRef());
        e.setCreatedAt(r.createdAt()); e.setUpdatedAt(r.updatedAt());
        return e;
    }
}
