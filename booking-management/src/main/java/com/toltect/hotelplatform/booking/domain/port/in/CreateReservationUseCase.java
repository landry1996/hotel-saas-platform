package com.toltect.hotelplatform.booking.domain.port.in;

import com.toltect.hotelplatform.booking.application.command.CreateReservationCommand;
import com.toltect.hotelplatform.booking.application.dto.ReservationDto;

public interface CreateReservationUseCase {
    ReservationDto createReservation(CreateReservationCommand command);
}
