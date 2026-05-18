package com.toltect.hotelplatform.housekeeping.domain.port.out;

import com.toltect.hotelplatform.housekeeping.domain.model.MaintenanceRequest;
import com.toltect.hotelplatform.housekeeping.domain.model.MaintenanceStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadMaintenanceRequestPort {
    Optional<MaintenanceRequest> loadById(UUID id);
    List<MaintenanceRequest> loadByRoomId(UUID roomId);
    List<MaintenanceRequest> loadByStatus(MaintenanceStatus status);
    List<MaintenanceRequest> loadByAssignedTechnicianId(UUID technicianId);
}
