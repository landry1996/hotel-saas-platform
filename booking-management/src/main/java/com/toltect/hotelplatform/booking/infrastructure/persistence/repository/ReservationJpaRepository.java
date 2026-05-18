package com.toltect.hotelplatform.booking.infrastructure.persistence.repository;

import com.toltect.hotelplatform.booking.infrastructure.persistence.entity.ReservationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ReservationJpaRepository extends JpaRepository<ReservationJpaEntity, UUID> {

    List<ReservationJpaEntity> findByClient_Id(UUID clientId);

    @Query("""
            select case when count(r) > 0 then true else false end
            from ReservationJpaEntity r
            where r.chambre.id = :roomId
              and r.statut in ('PENDING','CONFIRMED','CHECKED_IN')
              and r.dateArriveePrevue < :departureDate
              and r.dateDepartPrevue > :arrivalDate
            """)
    boolean existsActiveReservationConflict(@Param("roomId") UUID roomId,
                                            @Param("arrivalDate") LocalDate arrivalDate,
                                            @Param("departureDate") LocalDate departureDate);
}
