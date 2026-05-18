package com.toltect.hotelplatform.inventory.domain.port.out;

import com.toltect.hotelplatform.inventory.domain.model.RoomType;

public interface SaveRoomTypePort {
    RoomType save(RoomType roomType);
}
