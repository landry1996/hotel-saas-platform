package com.toltect.hotelplatform.housekeeping.infrastructure.persistence.repository;

import com.toltect.hotelplatform.housekeeping.infrastructure.persistence.entity.InspectionChecklistJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface InspectionChecklistJpaRepository extends JpaRepository<InspectionChecklistJpaEntity, UUID> {
    Optional<InspectionChecklistJpaEntity> findByTaskId(UUID taskId);
}
