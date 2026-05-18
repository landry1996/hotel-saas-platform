package com.toltect.hotelplatform.housekeeping.domain.port.in;

import com.toltect.hotelplatform.housekeeping.application.dto.MaintenanceRequestDto;

import java.util.UUID;

public interface AssignMaintenanceRequestUseCase {
    MaintenanceRequestDto assignRequest(UUID requestId, UUID technicianId);
}
