package com.toltect.hotelplatform.housekeeping.domain.port.out;

import com.toltect.hotelplatform.housekeeping.domain.model.RoomReadiness;

public interface SaveRoomReadinessPort {
    RoomReadiness save(RoomReadiness readiness);
}
