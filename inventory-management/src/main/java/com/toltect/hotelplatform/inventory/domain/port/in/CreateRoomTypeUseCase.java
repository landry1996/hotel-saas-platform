package com.toltect.hotelplatform.inventory.domain.port.in;

import com.toltect.hotelplatform.inventory.application.command.CreateRoomTypeCommand;
import com.toltect.hotelplatform.inventory.application.dto.RoomTypeDto;

public interface CreateRoomTypeUseCase {
    RoomTypeDto createRoomType(CreateRoomTypeCommand command);
}
