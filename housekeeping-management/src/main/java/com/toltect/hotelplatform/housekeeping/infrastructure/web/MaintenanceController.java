package com.toltect.hotelplatform.housekeeping.infrastructure.web;

import com.toltect.hotelplatform.housekeeping.application.command.CreateMaintenanceRequestCommand;
import com.toltect.hotelplatform.housekeeping.application.command.ResolveMaintenanceRequestCommand;
import com.toltect.hotelplatform.housekeeping.application.dto.IoTAlertDto;
import com.toltect.hotelplatform.housekeeping.application.dto.MaintenanceRequestDto;
import com.toltect.hotelplatform.housekeeping.domain.model.MaintenanceStatus;
import com.toltect.hotelplatform.housekeeping.domain.port.in.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceController {

    private final CreateMaintenanceRequestUseCase createUseCase;
    private final AssignMaintenanceRequestUseCase assignUseCase;
    private final ResolveMaintenanceRequestUseCase resolveUseCase;
    private final MaintenanceQueryUseCase queryUseCase;
    private final IoTAlertHookUseCase iotHookUseCase;

    public MaintenanceController(CreateMaintenanceRequestUseCase createUseCase,
                                 AssignMaintenanceRequestUseCase assignUseCase,
                                 ResolveMaintenanceRequestUseCase resolveUseCase,
                                 MaintenanceQueryUseCase queryUseCase,
                                 IoTAlertHookUseCase iotHookUseCase) {
        this.createUseCase = createUseCase;
        this.assignUseCase = assignUseCase;
        this.resolveUseCase = resolveUseCase;
        this.queryUseCase = queryUseCase;
        this.iotHookUseCase = iotHookUseCase;
    }

    @PostMapping
    public ResponseEntity<MaintenanceRequestDto> createRequest(@RequestBody CreateMaintenanceRequestCommand cmd) {
        return ResponseEntity.ok(createUseCase.createRequest(cmd));
    }

    @PostMapping("/{id}/assign")
    public ResponseEntity<MaintenanceRequestDto> assignRequest(@PathVariable UUID id,
                                                               @RequestParam UUID technicianId) {
        return ResponseEntity.ok(assignUseCase.assignRequest(id, technicianId));
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<MaintenanceRequestDto> resolveRequest(@PathVariable UUID id,
                                                                @RequestBody ResolveMaintenanceRequestCommand cmd) {
        return ResponseEntity.ok(resolveUseCase.resolveRequest(cmd));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MaintenanceRequestDto> findById(@PathVariable UUID id) {
        return queryUseCase.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/room/{roomId}")
    public ResponseEntity<List<MaintenanceRequestDto>> findByRoom(@PathVariable UUID roomId) {
        return ResponseEntity.ok(queryUseCase.findByRoom(roomId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<MaintenanceRequestDto>> findByStatus(@PathVariable MaintenanceStatus status) {
        return ResponseEntity.ok(queryUseCase.findByStatus(status));
    }

    @GetMapping("/technician/{technicianId}")
    public ResponseEntity<List<MaintenanceRequestDto>> findByTechnician(@PathVariable UUID technicianId) {
        return ResponseEntity.ok(queryUseCase.findByTechnician(technicianId));
    }

    @PostMapping("/iot-alert")
    public ResponseEntity<MaintenanceRequestDto> handleIoTAlert(@RequestBody IoTAlertDto alert) {
        return ResponseEntity.ok(iotHookUseCase.handleIoTAlert(alert));
    }
}
