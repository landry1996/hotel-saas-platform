package com.toltect.hotelplatform.housekeeping.application.command;

import com.toltect.hotelplatform.housekeeping.domain.model.MaintenancePriority;
import com.toltect.hotelplatform.housekeeping.domain.model.MaintenanceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateMaintenanceRequestCommand(
        @NotNull UUID roomId,
        @NotNull UUID reportedByStaffId,
        @NotNull MaintenanceType type,
        @NotNull MaintenancePriority priority,
        @NotBlank String description
) {}
