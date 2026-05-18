package com.toltect.hotelplatform.booking.domain.port.out;

import com.toltect.hotelplatform.booking.domain.model.Reservation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadReservationPort {
    Optional<Reservation> loadById(UUID reservationId);
    List<Reservation> loadAll();
    List<Reservation> loadByGuestId(UUID guestId);
}
