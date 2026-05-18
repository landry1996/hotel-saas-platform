package com.toltect.hotelplatform.restaurant.infrastructure.persistence;

import com.toltect.hotelplatform.restaurant.domain.model.DiningReservation;
import com.toltect.hotelplatform.restaurant.domain.port.out.LoadDiningReservationPort;
import com.toltect.hotelplatform.restaurant.domain.port.out.SaveDiningReservationPort;
import com.toltect.hotelplatform.restaurant.infrastructure.persistence.entity.DiningReservationJpaEntity;
import com.toltect.hotelplatform.restaurant.infrastructure.persistence.repository.DiningReservationJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class DiningReservationJpaAdapter implements SaveDiningReservationPort, LoadDiningReservationPort {

    private final DiningReservationJpaRepository repo;

    public DiningReservationJpaAdapter(DiningReservationJpaRepository repo) {
        this.repo = repo;
    }

    @Override public DiningReservation save(DiningReservation r) { return toDomain(repo.save(toEntity(r))); }
    @Override public Optional<DiningReservation> loadById(UUID id) { return repo.findById(id).map(this::toDomain); }
    @Override public List<DiningReservation> loadAll() { return repo.findAll().stream().map(this::toDomain).toList(); }

    private DiningReservation toDomain(DiningReservationJpaEntity e) {
        return new DiningReservation(e.getId(), e.getTableId(), e.getGuestId(), e.getPartySize(),
                e.getStatus(), e.getReservedAt(), e.getSpecialRequests(), e.getCreatedAt(), e.getUpdatedAt());
    }
    private DiningReservationJpaEntity toEntity(DiningReservation r) {
        DiningReservationJpaEntity e = new DiningReservationJpaEntity();
        e.setId(r.id()); e.setTableId(r.tableId()); e.setGuestId(r.guestId()); e.setPartySize(r.partySize());
        e.setStatus(r.status()); e.setReservedAt(r.reservedAt()); e.setSpecialRequests(r.specialRequests());
        e.setCreatedAt(r.createdAt()); e.setUpdatedAt(r.updatedAt());
        return e;
    }
}
