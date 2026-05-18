package com.toltect.hotelplatform.housekeeping.domain.port.in;

import com.toltect.hotelplatform.housekeeping.application.dto.RoomReadinessDto;
import com.toltect.hotelplatform.housekeeping.domain.model.ReadinessStatus;

import java.util.List;
import java.util.UUID;

public interface RoomReadinessUseCase {
    RoomReadinessDto getReadiness(UUID roomId);
    RoomReadinessDto markDirty(UUID roomId);
    RoomReadinessDto markReady(UUID roomId, UUID lastTaskId, UUID lastInspectionId);
    RoomReadinessDto markBlocked(UUID roomId, String reason);
    List<RoomReadinessDto> findByStatus(ReadinessStatus status);
}
