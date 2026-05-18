package com.toltect.hotelplatform.housekeeping.application.dto;

import com.toltect.hotelplatform.housekeeping.domain.model.MaintenancePriority;
import com.toltect.hotelplatform.housekeeping.domain.model.MaintenanceType;

import java.util.UUID;

/**
 * Incoming payload from an IoT sensor alert.
 * Caller maps sensor severity → MaintenancePriority before calling the hook.
 */
public record IoTAlertDto(
        UUID roomId,
        UUID reportedByStaffId,
        MaintenanceType alertType,
        MaintenancePriority severity,
        String message,
        String sensorRef
) {}
