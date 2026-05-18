package com.toltect.hotelplatform.housekeeping.domain.port.out;

import com.toltect.hotelplatform.housekeeping.domain.model.ReadinessStatus;
import com.toltect.hotelplatform.housekeeping.domain.model.RoomReadiness;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadRoomReadinessPort {
    Optional<RoomReadiness> loadByRoomId(UUID roomId);
    List<RoomReadiness> loadByStatus(ReadinessStatus status);
}
