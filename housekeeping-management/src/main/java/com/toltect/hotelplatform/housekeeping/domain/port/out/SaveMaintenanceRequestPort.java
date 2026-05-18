package com.toltect.hotelplatform.housekeeping.domain.port.out;

import com.toltect.hotelplatform.housekeeping.domain.model.MaintenanceRequest;

public interface SaveMaintenanceRequestPort {
    MaintenanceRequest save(MaintenanceRequest request);
}
