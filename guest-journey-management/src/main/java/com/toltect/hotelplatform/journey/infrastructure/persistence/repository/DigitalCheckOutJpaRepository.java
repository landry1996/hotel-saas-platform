package com.toltect.hotelplatform.journey.infrastructure.persistence.repository;

import com.toltect.hotelplatform.journey.infrastructure.persistence.entity.DigitalCheckOutJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DigitalCheckOutJpaRepository extends JpaRepository<DigitalCheckOutJpaEntity, UUID> {
    Optional<DigitalCheckOutJpaEntity> findByReservationId(UUID reservationId);
}
