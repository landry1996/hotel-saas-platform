package com.toltect.hotelplatform.housekeeping.domain.port.in;

import com.toltect.hotelplatform.housekeeping.application.command.CompleteTaskCommand;
import com.toltect.hotelplatform.housekeeping.application.dto.HousekeepingTaskDto;

public interface CompleteHousekeepingTaskUseCase {
    HousekeepingTaskDto completeTask(CompleteTaskCommand command);
}
