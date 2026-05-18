package com.toltect.hotelplatform.restaurant.domain.port.in;

import com.toltect.hotelplatform.restaurant.application.dto.DiningReservationDto;

import java.util.UUID;

public interface CancelDiningReservationUseCase {
    DiningReservationDto cancel(UUID reservationId);
}
