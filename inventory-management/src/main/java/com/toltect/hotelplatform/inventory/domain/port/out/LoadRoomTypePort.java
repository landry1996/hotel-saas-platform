package com.toltect.hotelplatform.inventory.domain.port.out;

import com.toltect.hotelplatform.inventory.domain.model.RoomType;

import java.util.Optional;
import java.util.UUID;

public interface LoadRoomTypePort {
    Optional<RoomType> loadById(UUID roomTypeId);
}
