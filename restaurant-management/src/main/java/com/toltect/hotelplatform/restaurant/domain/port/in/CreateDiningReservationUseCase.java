package com.toltect.hotelplatform.restaurant.domain.port.in;

import com.toltect.hotelplatform.restaurant.application.command.CreateDiningReservationCommand;
import com.toltect.hotelplatform.restaurant.application.dto.DiningReservationDto;

public interface CreateDiningReservationUseCase {
    DiningReservationDto createReservation(CreateDiningReservationCommand command);
}
