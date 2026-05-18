package com.toltect.hotelplatform.housekeeping.application.service;

import com.toltect.hotelplatform.housekeeping.application.command.CreateMaintenanceRequestCommand;
import com.toltect.hotelplatform.housekeeping.application.dto.IoTAlertDto;
import com.toltect.hotelplatform.housekeeping.application.dto.MaintenanceRequestDto;
import com.toltect.hotelplatform.housekeeping.domain.model.MaintenanceRequest;
import com.toltect.hotelplatform.housekeeping.domain.model.MaintenanceStatus;
import com.toltect.hotelplatform.housekeeping.domain.port.in.CreateMaintenanceRequestUseCase;
import com.toltect.hotelplatform.housekeeping.domain.port.in.IoTAlertHookUseCase;
import com.toltect.hotelplatform.housekeeping.domain.port.out.LoadMaintenanceRequestPort;
import com.toltect.hotelplatform.housekeeping.domain.port.out.SaveMaintenanceRequestPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Converts IoT sensor alerts into maintenance requests.
 * Replace with a real IoT adapter when sensor infrastructure is available.
 */
@Service
@Transactional
public class IoTAlertHookService implements IoTAlertHookUseCase {

    private final CreateMaintenanceRequestUseCase createMaintenance;
    private final SaveMaintenanceRequestPort savePort;
    private final LoadMaintenanceRequestPort loadPort;

    public IoTAlertHookService(CreateMaintenanceRequestUseCase createMaintenance,
                               SaveMaintenanceRequestPort savePort,
                               LoadMaintenanceRequestPort loadPort) {
        this.createMaintenance = createMaintenance;
        this.savePort = savePort;
        this.loadPort = loadPort;
    }

    @Override
    public MaintenanceRequestDto handleIoTAlert(IoTAlertDto alert) {
        CreateMaintenanceRequestCommand cmd = new CreateMaintenanceRequestCommand(
                alert.roomId(), alert.reportedByStaffId(),
                alert.alertType(), alert.severity(),
                "[IoT:%s] %s".formatted(alert.sensorRef(), alert.message()));
        MaintenanceRequestDto dto = createMaintenance.createRequest(cmd);

        // stamp iotAlertRef on the saved entity
        loadPort.loadById(dto.id()).ifPresent(req -> {
            MaintenanceRequest stamped = new MaintenanceRequest(
                    req.id(), req.roomId(), req.reportedByStaffId(),
                    req.type(), req.priority(), MaintenanceStatus.OPEN,
                    req.description(), null, null, null, null,
                    alert.sensorRef(), req.createdAt(), OffsetDateTime.now());
            savePort.save(stamped);
        });
        return dto;
    }
}
