package com.toltect.hotelplatform.event.domain.port.in;

import com.toltect.hotelplatform.event.application.command.CreateHotelEventCommand;
import com.toltect.hotelplatform.event.application.dto.HotelEventDto;

public interface CreateHotelEventUseCase {
    HotelEventDto createEvent(CreateHotelEventCommand command);
}
