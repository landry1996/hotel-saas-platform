package com.toltect.hotelplatform.inventory.domain.port.out;

import com.toltect.hotelplatform.inventory.domain.model.Room;

public interface SaveRoomPort {
    Room save(Room room);
}
