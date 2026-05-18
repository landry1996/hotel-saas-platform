package com.toltect.hotelplatform.booking.infrastructure.persistence;

import com.toltect.hotelplatform.booking.domain.port.out.ReservationConflictCheckPort;
import com.toltect.hotelplatform.booking.infrastructure.persistence.repository.ReservationJpaRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

@Component
public class ReservationConflictJpaAdapter implements ReservationConflictCheckPort {
    private final ReservationJpaRepository reservationJpaRepository;

    public ReservationConflictJpaAdapter(ReservationJpaRepository reservationJpaRepository) {
        this.reservationJpaRepository = reservationJpaRepository;
    }

    @Override
    public boolean existsActiveReservationConflict(UUID roomId, LocalDate arrivalDate, LocalDate departureDate) {
        return reservationJpaRepository.existsActiveReservationConflict(roomId, arrivalDate, departureDate);
    }
}
