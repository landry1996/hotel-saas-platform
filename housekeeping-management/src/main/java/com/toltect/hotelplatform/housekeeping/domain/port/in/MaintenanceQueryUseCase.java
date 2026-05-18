package com.toltect.hotelplatform.housekeeping.domain.port.in;

import com.toltect.hotelplatform.housekeeping.application.dto.MaintenanceRequestDto;
import com.toltect.hotelplatform.housekeeping.domain.model.MaintenanceStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MaintenanceQueryUseCase {
    Optional<MaintenanceRequestDto> findById(UUID id);
    List<MaintenanceRequestDto> findByRoom(UUID roomId);
    List<MaintenanceRequestDto> findByStatus(MaintenanceStatus status);
    List<MaintenanceRequestDto> findByTechnician(UUID technicianId);
}
