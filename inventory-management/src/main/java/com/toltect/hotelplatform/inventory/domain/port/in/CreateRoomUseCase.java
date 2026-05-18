package com.toltect.hotelplatform.inventory.domain.port.in;

import com.toltect.hotelplatform.inventory.application.command.CreateRoomCommand;
import com.toltect.hotelplatform.inventory.application.dto.RoomDto;

public interface CreateRoomUseCase {
    RoomDto createRoom(CreateRoomCommand command);
}
