package com.toltect.hotelplatform.housekeeping.domain.port.in;

import com.toltect.hotelplatform.housekeeping.application.command.CreateHousekeepingTaskCommand;
import com.toltect.hotelplatform.housekeeping.application.dto.HousekeepingTaskDto;

public interface CreateHousekeepingTaskUseCase {
    HousekeepingTaskDto createTask(CreateHousekeepingTaskCommand command);
}
