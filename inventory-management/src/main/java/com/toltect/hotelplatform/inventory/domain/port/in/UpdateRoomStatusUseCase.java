package com.toltect.hotelplatform.inventory.domain.port.in;

import com.toltect.hotelplatform.inventory.application.command.UpdateRoomStatusCommand;
import com.toltect.hotelplatform.inventory.application.dto.RoomDto;

public interface UpdateRoomStatusUseCase {
    RoomDto updateStatus(UpdateRoomStatusCommand command);
}
