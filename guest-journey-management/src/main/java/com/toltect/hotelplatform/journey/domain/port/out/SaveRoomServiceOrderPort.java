package com.toltect.hotelplatform.journey.domain.port.out;

import com.toltect.hotelplatform.journey.domain.model.RoomServiceOrder;

public interface SaveRoomServiceOrderPort {
    RoomServiceOrder save(RoomServiceOrder order);
}
