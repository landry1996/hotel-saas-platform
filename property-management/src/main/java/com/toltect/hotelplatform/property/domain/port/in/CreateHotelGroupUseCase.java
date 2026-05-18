package com.toltect.hotelplatform.property.domain.port.in;

import com.toltect.hotelplatform.property.application.command.CreateHotelGroupCommand;
import com.toltect.hotelplatform.property.application.dto.HotelGroupDto;

public interface CreateHotelGroupUseCase {
    HotelGroupDto create(CreateHotelGroupCommand command);
}
