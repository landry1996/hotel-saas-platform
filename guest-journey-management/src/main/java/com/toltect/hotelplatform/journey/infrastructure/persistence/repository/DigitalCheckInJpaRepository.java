package com.toltect.hotelplatform.journey.infrastructure.persistence.repository;

import com.toltect.hotelplatform.journey.infrastructure.persistence.entity.DigitalCheckInJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DigitalCheckInJpaRepository extends JpaRepository<DigitalCheckInJpaEntity, UUID> {
    Optional<DigitalCheckInJpaEntity> findByReservationId(UUID reservationId);
}
