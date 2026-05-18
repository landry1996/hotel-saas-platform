package com.toltect.hotelplatform.housekeeping.domain.port.in;

import com.toltect.hotelplatform.housekeeping.application.command.ResolveMaintenanceRequestCommand;
import com.toltect.hotelplatform.housekeeping.application.dto.MaintenanceRequestDto;

public interface ResolveMaintenanceRequestUseCase {
    MaintenanceRequestDto resolveRequest(ResolveMaintenanceRequestCommand command);
}
