package com.toltect.hotelplatform.booking.domain.port.in;

import com.toltect.hotelplatform.booking.application.dto.ReservationDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookingQueryUseCase {
    Optional<ReservationDto> findReservationById(UUID reservationId);
    List<ReservationDto> listReservations();
    List<ReservationDto> listReservationsByGuest(UUID guestId);
}
