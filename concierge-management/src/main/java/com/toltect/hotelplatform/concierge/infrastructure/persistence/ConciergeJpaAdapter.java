package com.toltect.hotelplatform.concierge.infrastructure.persistence;

import com.toltect.hotelplatform.concierge.domain.model.ConciergeRequest;
import com.toltect.hotelplatform.concierge.domain.port.out.LoadConciergeRequestPort;
import com.toltect.hotelplatform.concierge.domain.port.out.SaveConciergeRequestPort;
import com.toltect.hotelplatform.concierge.infrastructure.persistence.entity.ConciergeRequestJpaEntity;
import com.toltect.hotelplatform.concierge.infrastructure.persistence.repository.ConciergeRequestJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ConciergeJpaAdapter implements SaveConciergeRequestPort, LoadConciergeRequestPort {

    private final ConciergeRequestJpaRepository repo;

    public ConciergeJpaAdapter(ConciergeRequestJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public ConciergeRequest save(ConciergeRequest r) { return toDomain(repo.save(toEntity(r))); }

    @Override
    public Optional<ConciergeRequest> loadById(UUID id) { return repo.findById(id).map(this::toDomain); }

    @Override
    public List<ConciergeRequest> loadAll() { return repo.findAll().stream().map(this::toDomain).toList(); }

    private ConciergeRequest toDomain(ConciergeRequestJpaEntity e) {
        return new ConciergeRequest(e.getId(), e.getGuestId(), e.getType(), e.getStatus(), e.getDetails(),
                e.getAssignedStaffId(), e.getResolution(), e.getRequestedAt(), e.getCompletedAt(),
                e.getCreatedAt(), e.getUpdatedAt());
    }

    private ConciergeRequestJpaEntity toEntity(ConciergeRequest r) {
        ConciergeRequestJpaEntity e = new ConciergeRequestJpaEntity();
        e.setId(r.id()); e.setGuestId(r.guestId()); e.setType(r.type()); e.setStatus(r.status());
        e.setDetails(r.details()); e.setAssignedStaffId(r.assignedStaffId()); e.setResolution(r.resolution());
        e.setRequestedAt(r.requestedAt()); e.setCompletedAt(r.completedAt());
        e.setCreatedAt(r.createdAt()); e.setUpdatedAt(r.updatedAt());
        return e;
    }
}
