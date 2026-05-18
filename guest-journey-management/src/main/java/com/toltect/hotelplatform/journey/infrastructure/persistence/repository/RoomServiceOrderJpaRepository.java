package com.toltect.hotelplatform.journey.infrastructure.persistence.repository;

import com.toltect.hotelplatform.journey.infrastructure.persistence.entity.RoomServiceOrderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RoomServiceOrderJpaRepository extends JpaRepository<RoomServiceOrderJpaEntity, UUID> {
    List<RoomServiceOrderJpaEntity> findByReservationId(UUID reservationId);
}
