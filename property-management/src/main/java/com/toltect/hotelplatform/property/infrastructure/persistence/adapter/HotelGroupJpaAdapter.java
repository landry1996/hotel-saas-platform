package com.toltect.hotelplatform.property.infrastructure.persistence.adapter;

import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.HotelGroupJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.HotelGroupJpaRepository;
import com.toltect.hotelplatform.property.domain.model.GroupStatus;
import com.toltect.hotelplatform.property.domain.model.HotelGroup;
import com.toltect.hotelplatform.property.domain.port.out.LoadHotelGroupPort;
import com.toltect.hotelplatform.property.domain.port.out.SaveHotelGroupPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class HotelGroupJpaAdapter implements LoadHotelGroupPort, SaveHotelGroupPort {

    private final HotelGroupJpaRepository repository;

    public HotelGroupJpaAdapter(HotelGroupJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<HotelGroup> loadById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<HotelGroup> loadByCode(String code) {
        return repository.findByCode(code).map(this::toDomain);
    }

    @Override
    public List<HotelGroup> loadAll() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public HotelGroup save(HotelGroup group) {
        return toDomain(repository.save(toEntity(group)));
    }

    private HotelGroup toDomain(HotelGroupJpaEntity e) {
        return new HotelGroup(e.getId(), e.getCode(), e.getName(), e.getHqCountryCode(),
                GroupStatus.valueOf(e.getStatus()), e.getCreatedAt(), e.getUpdatedAt());
    }

    private HotelGroupJpaEntity toEntity(HotelGroup g) {
        HotelGroupJpaEntity e = new HotelGroupJpaEntity();
        e.setId(g.id());
        e.setCode(g.code());
        e.setName(g.name());
        e.setHqCountryCode(g.hqCountryCode());
        e.setStatus(g.status().name());
        return e;
    }
}
