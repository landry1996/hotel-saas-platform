package com.toltect.hotelplatform.housekeeping.infrastructure.persistence;

import com.toltect.hotelplatform.housekeeping.domain.model.ReadinessStatus;
import com.toltect.hotelplatform.housekeeping.domain.model.RoomReadiness;
import com.toltect.hotelplatform.housekeeping.domain.port.out.LoadRoomReadinessPort;
import com.toltect.hotelplatform.housekeeping.domain.port.out.SaveRoomReadinessPort;
import com.toltect.hotelplatform.housekeeping.infrastructure.persistence.entity.RoomReadinessJpaEntity;
import com.toltect.hotelplatform.housekeeping.infrastructure.persistence.repository.RoomReadinessJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class RoomReadinessJpaAdapter implements SaveRoomReadinessPort, LoadRoomReadinessPort {

    private final RoomReadinessJpaRepository repo;

    public RoomReadinessJpaAdapter(RoomReadinessJpaRepository repo) { this.repo = repo; }

    @Override
    public RoomReadiness save(RoomReadiness r) { return toDomain(repo.save(toEntity(r))); }

    @Override
    public Optional<RoomReadiness> loadByRoomId(UUID roomId) { return repo.findById(roomId).map(this::toDomain); }

    @Override
    public List<RoomReadiness> loadByStatus(ReadinessStatus status) {
        return repo.findByStatus(status).stream().map(this::toDomain).toList();
    }

    private RoomReadiness toDomain(RoomReadinessJpaEntity e) {
        return new RoomReadiness(e.getRoomId(), e.getStatus(), e.getLastTaskId(),
                e.getLastInspectionId(), e.getBlockedReason(), e.getUpdatedAt());
    }

    private RoomReadinessJpaEntity toEntity(RoomReadiness r) {
        RoomReadinessJpaEntity e = new RoomReadinessJpaEntity();
        e.setRoomId(r.roomId()); e.setStatus(r.status());
        e.setLastTaskId(r.lastTaskId()); e.setLastInspectionId(r.lastInspectionId());
        e.setBlockedReason(r.blockedReason()); e.setUpdatedAt(r.updatedAt());
        return e;
    }
}
