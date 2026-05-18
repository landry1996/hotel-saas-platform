package com.toltect.hotelplatform.housekeeping.domain.port.in;

import com.toltect.hotelplatform.housekeeping.application.dto.IoTAlertDto;
import com.toltect.hotelplatform.housekeeping.application.dto.MaintenanceRequestDto;

/**
 * Hook for future IoT sensor integrations.
 * Replace implementation when real sensor adapters are available.
 */
public interface IoTAlertHookUseCase {
    MaintenanceRequestDto handleIoTAlert(IoTAlertDto alert);
}
