package com.toltect.hotelplatform.booking.domain.port.in;

import com.toltect.hotelplatform.booking.application.dto.StayDto;

import java.util.UUID;

public interface CheckOutUseCase {
    StayDto checkOut(UUID reservationId);
}
