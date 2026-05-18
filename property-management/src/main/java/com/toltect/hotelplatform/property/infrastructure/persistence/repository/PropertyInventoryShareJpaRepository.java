package com.toltect.hotelplatform.property.infrastructure.persistence.repository;

import com.toltect.hotelplatform.property.infrastructure.persistence.entity.PropertyInventoryShareJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface PropertyInventoryShareJpaRepository
        extends JpaRepository<PropertyInventoryShareJpaEntity, UUID> {

    List<PropertyInventoryShareJpaEntity> findBySourcePropertyId(UUID sourcePropertyId);
    List<PropertyInventoryShareJpaEntity> findByTargetPropertyId(UUID targetPropertyId);

    @Query("SELECT s FROM PropertyInventoryShareJpaEntity s " +
           "WHERE s.sourcePropertyId = :id " +
           "AND s.effectiveFrom <= :today " +
           "AND (s.effectiveTo IS NULL OR s.effectiveTo > :today)")
    List<PropertyInventoryShareJpaEntity> findActiveBySourcePropertyId(
            @Param("id") UUID id, @Param("today") LocalDate today);
}
