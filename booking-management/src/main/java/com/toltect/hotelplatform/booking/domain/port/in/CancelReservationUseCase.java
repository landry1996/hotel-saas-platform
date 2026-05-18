package com.toltect.hotelplatform.booking.domain.port.in;

import com.toltect.hotelplatform.booking.application.dto.ReservationDto;

import java.util.UUID;

public interface CancelReservationUseCase {
    ReservationDto cancelReservation(UUID reservationId);
}
