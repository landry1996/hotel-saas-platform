package com.toltect.hotelplatform.housekeeping.domain.port.in;

import com.toltect.hotelplatform.housekeeping.application.dto.HousekeepingTaskDto;

import java.util.UUID;

public interface StartHousekeepingTaskUseCase {
    HousekeepingTaskDto startTask(UUID taskId);
}
