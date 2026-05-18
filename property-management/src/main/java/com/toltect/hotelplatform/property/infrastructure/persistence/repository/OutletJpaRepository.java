package com.toltect.hotelplatform.property.infrastructure.persistence.repository;

import com.toltect.hotelplatform.property.infrastructure.persistence.entity.OutletJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OutletJpaRepository extends JpaRepository<OutletJpaEntity, UUID> {
    List<OutletJpaEntity> findByPropertyId(UUID propertyId);
}
