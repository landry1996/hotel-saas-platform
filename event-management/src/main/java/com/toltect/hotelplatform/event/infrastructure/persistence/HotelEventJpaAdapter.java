package com.toltect.hotelplatform.event.infrastructure.persistence;

import com.toltect.hotelplatform.event.domain.model.HotelEvent;
import com.toltect.hotelplatform.event.domain.port.out.LoadHotelEventPort;
import com.toltect.hotelplatform.event.domain.port.out.SaveHotelEventPort;
import com.toltect.hotelplatform.event.infrastructure.persistence.entity.HotelEventJpaEntity;
import com.toltect.hotelplatform.event.infrastructure.persistence.repository.HotelEventJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class HotelEventJpaAdapter implements SaveHotelEventPort, LoadHotelEventPort {

    private final HotelEventJpaRepository repo;

    public HotelEventJpaAdapter(HotelEventJpaRepository repo) {
        this.repo = repo;
    }

    @Override public HotelEvent save(HotelEvent e) { return toDomain(repo.save(toEntity(e))); }
    @Override public Optional<HotelEvent> loadById(UUID id) { return repo.findById(id).map(this::toDomain); }
    @Override public List<HotelEvent> loadAll() { return repo.findAll().stream().map(this::toDomain).toList(); }

    private HotelEvent toDomain(HotelEventJpaEntity e) {
        return new HotelEvent(e.getId(), e.getName(), e.getDescription(), e.getVenue(), e.getMaxCapacity(),
                e.getPricePerPerson(), e.getCurrency(), e.getStatus(), e.getStartAt(), e.getEndAt(),
                e.getCreatedAt(), e.getUpdatedAt());
    }
    private HotelEventJpaEntity toEntity(HotelEvent e) {
        HotelEventJpaEntity entity = new HotelEventJpaEntity();
        entity.setId(e.id()); entity.setName(e.name()); entity.setDescription(e.description());
        entity.setVenue(e.venue()); entity.setMaxCapacity(e.maxCapacity()); entity.setPricePerPerson(e.pricePerPerson());
        entity.setCurrency(e.currency()); entity.setStatus(e.status()); entity.setStartAt(e.startAt());
        entity.setEndAt(e.endAt()); entity.setCreatedAt(e.createdAt()); entity.setUpdatedAt(e.updatedAt());
        return entity;
    }
}
