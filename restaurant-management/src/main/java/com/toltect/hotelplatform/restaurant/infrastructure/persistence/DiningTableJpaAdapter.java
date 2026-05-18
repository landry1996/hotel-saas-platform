package com.toltect.hotelplatform.restaurant.infrastructure.persistence;

import com.toltect.hotelplatform.restaurant.domain.model.DiningTable;
import com.toltect.hotelplatform.restaurant.domain.port.out.LoadDiningTablePort;
import com.toltect.hotelplatform.restaurant.domain.port.out.SaveDiningTablePort;
import com.toltect.hotelplatform.restaurant.infrastructure.persistence.entity.DiningTableJpaEntity;
import com.toltect.hotelplatform.restaurant.infrastructure.persistence.repository.DiningTableJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class DiningTableJpaAdapter implements SaveDiningTablePort, LoadDiningTablePort {

    private final DiningTableJpaRepository repo;

    public DiningTableJpaAdapter(DiningTableJpaRepository repo) {
        this.repo = repo;
    }

    @Override public DiningTable save(DiningTable t) { return toDomain(repo.save(toEntity(t))); }
    @Override public Optional<DiningTable> loadById(UUID id) { return repo.findById(id).map(this::toDomain); }
    @Override public List<DiningTable> loadAll() { return repo.findAll().stream().map(this::toDomain).toList(); }

    private DiningTable toDomain(DiningTableJpaEntity e) {
        return new DiningTable(e.getId(), e.getTableNumber(), e.getCapacity(), e.getStatus(),
                e.getLocation(), e.getCreatedAt(), e.getUpdatedAt());
    }
    private DiningTableJpaEntity toEntity(DiningTable t) {
        DiningTableJpaEntity e = new DiningTableJpaEntity();
        e.setId(t.id()); e.setTableNumber(t.tableNumber()); e.setCapacity(t.capacity());
        e.setStatus(t.status()); e.setLocation(t.location()); e.setCreatedAt(t.createdAt()); e.setUpdatedAt(t.updatedAt());
        return e;
    }
}
