package com.toltect.hotelplatform.booking.infrastructure.persistence.repository;

import com.toltect.hotelplatform.booking.infrastructure.persistence.entity.SejourJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SejourJpaRepository extends JpaRepository<SejourJpaEntity, UUID> {
    Optional<SejourJpaEntity> findByReservation_Id(UUID reservationId);

    @Query("SELECT s.reservation.id FROM SejourJpaEntity s WHERE s.id = :stayId")
    Optional<UUID> findReservationIdByStayId(@Param("stayId") UUID stayId);
}
