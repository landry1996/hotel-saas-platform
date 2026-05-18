package com.toltect.hotelplatform.event.domain.port.in;

import com.toltect.hotelplatform.event.application.dto.HotelEventDto;

import java.util.UUID;

public interface CancelHotelEventUseCase {
    HotelEventDto cancelEvent(UUID eventId);
}
