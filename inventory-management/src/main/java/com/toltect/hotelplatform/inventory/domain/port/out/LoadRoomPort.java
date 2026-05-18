package com.toltect.hotelplatform.inventory.domain.port.out;

import com.toltect.hotelplatform.inventory.domain.model.Room;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadRoomPort {
    Optional<Room> loadById(UUID roomId);
    List<Room> loadAll();
}
