package com.toltect.hotelplatform.serviceops.infrastructure.persistence;

import com.toltect.hotelplatform.serviceops.domain.model.ServiceRequest;
import com.toltect.hotelplatform.serviceops.domain.model.ServiceRequestStatus;
import com.toltect.hotelplatform.serviceops.domain.port.out.LoadServiceRequestPort;
import com.toltect.hotelplatform.serviceops.domain.port.out.SaveServiceRequestPort;
import com.toltect.hotelplatform.serviceops.infrastructure.persistence.entity.ServiceRequestJpaEntity;
import com.toltect.hotelplatform.serviceops.infrastructure.persistence.repository.ServiceRequestJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ServiceRequestJpaAdapter implements SaveServiceRequestPort, LoadServiceRequestPort {

    private final ServiceRequestJpaRepository repo;

    public ServiceRequestJpaAdapter(ServiceRequestJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public ServiceRequest save(ServiceRequest request) {
        return toDomain(repo.save(toEntity(request)));
    }

    @Override
    public Optional<ServiceRequest> loadById(UUID id) {
        return repo.findById(id).map(this::toDomain);
    }

    @Override
    public List<ServiceRequest> loadAll() {
        return repo.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<ServiceRequest> loadByStatus(ServiceRequestStatus status) {
        return repo.findByStatus(status).stream().map(this::toDomain).toList();
    }

    private ServiceRequest toDomain(ServiceRequestJpaEntity e) {
        return new ServiceRequest(e.getId(), e.getGuestId(), e.getRoomNumber(), e.getType(), e.getStatus(),
                e.getNotes(), e.getAssignedStaffId(), e.getRequestedAt(), e.getResolvedAt(),
                e.getCreatedAt(), e.getUpdatedAt());
    }

    private ServiceRequestJpaEntity toEntity(ServiceRequest r) {
        ServiceRequestJpaEntity e = new ServiceRequestJpaEntity();
        e.setId(r.id()); e.setGuestId(r.guestId()); e.setRoomNumber(r.roomNumber());
        e.setType(r.type()); e.setStatus(r.status()); e.setNotes(r.notes());
        e.setAssignedStaffId(r.assignedStaffId()); e.setRequestedAt(r.requestedAt());
        e.setResolvedAt(r.resolvedAt()); e.setCreatedAt(r.createdAt()); e.setUpdatedAt(r.updatedAt());
        return e;
    }
}
