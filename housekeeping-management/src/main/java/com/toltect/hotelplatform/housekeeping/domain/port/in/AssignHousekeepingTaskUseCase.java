package com.toltect.hotelplatform.housekeeping.domain.port.in;

import com.toltect.hotelplatform.housekeeping.application.command.AssignTaskCommand;
import com.toltect.hotelplatform.housekeeping.application.dto.HousekeepingTaskDto;

public interface AssignHousekeepingTaskUseCase {
    HousekeepingTaskDto assignTask(AssignTaskCommand command);
}
