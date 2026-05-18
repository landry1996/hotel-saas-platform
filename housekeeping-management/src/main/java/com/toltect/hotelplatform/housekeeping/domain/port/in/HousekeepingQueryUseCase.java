package com.toltect.hotelplatform.housekeeping.domain.port.in;

import com.toltect.hotelplatform.housekeeping.application.dto.HousekeepingTaskDto;
import com.toltect.hotelplatform.housekeeping.domain.model.TaskStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HousekeepingQueryUseCase {
    Optional<HousekeepingTaskDto> findTaskById(UUID id);
    List<HousekeepingTaskDto> findTasksByRoom(UUID roomId);
    List<HousekeepingTaskDto> findTasksByStaff(UUID staffId);
    List<HousekeepingTaskDto> findTasksByStatus(TaskStatus status);
}
