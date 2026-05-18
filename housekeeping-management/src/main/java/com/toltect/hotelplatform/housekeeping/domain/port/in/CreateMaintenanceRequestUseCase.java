package com.toltect.hotelplatform.housekeeping.domain.port.in;

import com.toltect.hotelplatform.housekeeping.application.command.CreateMaintenanceRequestCommand;
import com.toltect.hotelplatform.housekeeping.application.dto.MaintenanceRequestDto;

public interface CreateMaintenanceRequestUseCase {
    MaintenanceRequestDto createRequest(CreateMaintenanceRequestCommand command);
}
