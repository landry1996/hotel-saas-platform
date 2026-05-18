package com.toltect.hotelplatform.housekeeping.infrastructure.persistence.repository;

import com.toltect.hotelplatform.housekeeping.domain.model.ReadinessStatus;
import com.toltect.hotelplatform.housekeeping.infrastructure.persistence.entity.RoomReadinessJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RoomReadinessJpaRepository extends JpaRepository<RoomReadinessJpaEntity, UUID> {
    List<RoomReadinessJpaEntity> findByStatus(ReadinessStatus status);
}
