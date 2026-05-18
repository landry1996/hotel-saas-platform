package com.toltect.hotelplatform.property.infrastructure.persistence.adapter;

import com.toltect.hotelplatform.property.domain.model.Outlet;
import com.toltect.hotelplatform.property.domain.model.OutletStatus;
import com.toltect.hotelplatform.property.domain.model.OutletType;
import com.toltect.hotelplatform.property.domain.port.out.LoadOutletPort;
import com.toltect.hotelplatform.property.domain.port.out.SaveOutletPort;
import com.toltect.hotelplatform.property.infrastructure.persistence.entity.OutletJpaEntity;
import com.toltect.hotelplatform.property.infrastructure.persistence.repository.OutletJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class OutletJpaAdapter implements LoadOutletPort, SaveOutletPort {

    private final OutletJpaRepository repository;

    public OutletJpaAdapter(OutletJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Outlet> loadByPropertyId(UUID propertyId) {
        return repository.findByPropertyId(propertyId).stream().map(this::toDomain).toList();
    }

    @Override
    public Outlet save(Outlet outlet) {
        return toDomain(repository.save(toEntity(outlet)));
    }

    private Outlet toDomain(OutletJpaEntity e) {
        return new Outlet(e.getId(), e.getPropertyId(), e.getName(),
                OutletType.valueOf(e.getOutletType()), e.getCapacity(),
                OutletStatus.valueOf(e.getStatus()), e.getCreatedAt(), e.getUpdatedAt());
    }

    private OutletJpaEntity toEntity(Outlet o) {
        OutletJpaEntity e = new OutletJpaEntity();
        e.setId(o.id());
        e.setPropertyId(o.propertyId());
        e.setName(o.name());
        e.setOutletType(o.type().name());
        e.setCapacity(o.capacity());
        e.setStatus(o.status().name());
        return e;
    }
}
