package com.toltect.hotelplatform.property.infrastructure.persistence.adapter;

import com.toltect.hotelplatform.property.domain.model.Property;
import com.toltect.hotelplatform.property.domain.model.PropertyStatus;
import com.toltect.hotelplatform.property.domain.port.out.LoadPropertyPort;
import com.toltect.hotelplatform.property.domain.port.out.SavePropertyPort;
import com.toltect.hotelplatform.property.infrastructure.persistence.entity.PropertyJpaEntity;
import com.toltect.hotelplatform.property.infrastructure.persistence.repository.PropertyJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class PropertyJpaAdapter implements LoadPropertyPort, SavePropertyPort {

    private final PropertyJpaRepository repository;

    public PropertyJpaAdapter(PropertyJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Property> loadById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Property> loadByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId).map(this::toDomain);
    }

    @Override
    public List<Property> loadByGroupId(UUID groupId) {
        return repository.findByGroupId(groupId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Property> loadAll() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public Property save(Property property) {
        return toDomain(repository.save(toEntity(property)));
    }

    private Property toDomain(PropertyJpaEntity e) {
        return new Property(e.getId(), e.getGroupId(), e.getTenantId(), e.getPropertyCode(),
                e.getName(), e.getCountryCode(), e.getCity(), e.getStarRating(), e.getTimezone(),
                PropertyStatus.valueOf(e.getStatus()), e.getCreatedAt(), e.getUpdatedAt());
    }

    private PropertyJpaEntity toEntity(Property p) {
        PropertyJpaEntity e = new PropertyJpaEntity();
        e.setId(p.id());
        e.setGroupId(p.groupId());
        e.setTenantId(p.tenantId());
        e.setPropertyCode(p.propertyCode());
        e.setName(p.name());
        e.setCountryCode(p.countryCode());
        e.setCity(p.city());
        e.setStarRating(p.starRating());
        e.setTimezone(p.timezone());
        e.setStatus(p.status().name());
        return e;
    }
}
