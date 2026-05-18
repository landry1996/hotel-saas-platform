package com.toltect.hotelplatform.housekeeping.domain.port.out;

import com.toltect.hotelplatform.housekeeping.domain.model.HousekeepingTask;
import com.toltect.hotelplatform.housekeeping.domain.model.TaskStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadHousekeepingTaskPort {
    Optional<HousekeepingTask> loadById(UUID id);
    List<HousekeepingTask> loadByRoomId(UUID roomId);
    List<HousekeepingTask> loadByAssignedStaffId(UUID staffId);
    List<HousekeepingTask> loadByStatus(TaskStatus status);
}
