package com.toltect.hotelplatform.housekeeping.infrastructure.web;

import com.toltect.hotelplatform.housekeeping.application.command.AssignTaskCommand;
import com.toltect.hotelplatform.housekeeping.application.command.CompleteTaskCommand;
import com.toltect.hotelplatform.housekeeping.application.command.CreateHousekeepingTaskCommand;
import com.toltect.hotelplatform.housekeeping.application.command.SubmitInspectionCommand;
import com.toltect.hotelplatform.housekeeping.application.dto.HousekeepingTaskDto;
import com.toltect.hotelplatform.housekeeping.application.dto.InspectionChecklistDto;
import com.toltect.hotelplatform.housekeeping.application.dto.RoomReadinessDto;
import com.toltect.hotelplatform.housekeeping.domain.model.ReadinessStatus;
import com.toltect.hotelplatform.housekeeping.domain.model.TaskStatus;
import com.toltect.hotelplatform.housekeeping.domain.port.in.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/housekeeping")
public class HousekeepingController {

    private final CreateHousekeepingTaskUseCase createUseCase;
    private final AssignHousekeepingTaskUseCase assignUseCase;
    private final StartHousekeepingTaskUseCase startUseCase;
    private final CompleteHousekeepingTaskUseCase completeUseCase;
    private final HousekeepingQueryUseCase queryUseCase;
    private final SubmitInspectionUseCase inspectionUseCase;
    private final RoomReadinessUseCase readinessUseCase;

    public HousekeepingController(CreateHousekeepingTaskUseCase createUseCase,
                                  AssignHousekeepingTaskUseCase assignUseCase,
                                  StartHousekeepingTaskUseCase startUseCase,
                                  CompleteHousekeepingTaskUseCase completeUseCase,
                                  HousekeepingQueryUseCase queryUseCase,
                                  SubmitInspectionUseCase inspectionUseCase,
                                  RoomReadinessUseCase readinessUseCase) {
        this.createUseCase = createUseCase;
        this.assignUseCase = assignUseCase;
        this.startUseCase = startUseCase;
        this.completeUseCase = completeUseCase;
        this.queryUseCase = queryUseCase;
        this.inspectionUseCase = inspectionUseCase;
        this.readinessUseCase = readinessUseCase;
    }

    // --- Tasks ---

    @PostMapping("/tasks")
    public ResponseEntity<HousekeepingTaskDto> createTask(@RequestBody CreateHousekeepingTaskCommand cmd) {
        return ResponseEntity.ok(createUseCase.createTask(cmd));
    }

    @PostMapping("/tasks/{id}/assign")
    public ResponseEntity<HousekeepingTaskDto> assignTask(@PathVariable UUID id,
                                                          @RequestParam UUID staffId) {
        return ResponseEntity.ok(assignUseCase.assignTask(new AssignTaskCommand(id, staffId)));
    }

    @PostMapping("/tasks/{id}/start")
    public ResponseEntity<HousekeepingTaskDto> startTask(@PathVariable UUID id) {
        return ResponseEntity.ok(startUseCase.startTask(id));
    }

    @PostMapping("/tasks/{id}/complete")
    public ResponseEntity<HousekeepingTaskDto> completeTask(@PathVariable UUID id,
                                                            @RequestParam(required = false) String notes) {
        return ResponseEntity.ok(completeUseCase.completeTask(new CompleteTaskCommand(id, notes)));
    }

    @GetMapping("/tasks/{id}")
    public ResponseEntity<HousekeepingTaskDto> findById(@PathVariable UUID id) {
        return queryUseCase.findTaskById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/tasks/room/{roomId}")
    public ResponseEntity<List<HousekeepingTaskDto>> findByRoom(@PathVariable UUID roomId) {
        return ResponseEntity.ok(queryUseCase.findTasksByRoom(roomId));
    }

    @GetMapping("/tasks/staff/{staffId}")
    public ResponseEntity<List<HousekeepingTaskDto>> findByStaff(@PathVariable UUID staffId) {
        return ResponseEntity.ok(queryUseCase.findTasksByStaff(staffId));
    }

    @GetMapping("/tasks/status/{status}")
    public ResponseEntity<List<HousekeepingTaskDto>> findByStatus(@PathVariable TaskStatus status) {
        return ResponseEntity.ok(queryUseCase.findTasksByStatus(status));
    }

    // --- Inspections ---

    @PostMapping("/inspections")
    public ResponseEntity<InspectionChecklistDto> submitInspection(@RequestBody SubmitInspectionCommand cmd) {
        return ResponseEntity.ok(inspectionUseCase.submitInspection(cmd));
    }

    @GetMapping("/inspections/task/{taskId}")
    public ResponseEntity<InspectionChecklistDto> findInspection(@PathVariable UUID taskId) {
        return inspectionUseCase.findByTaskId(taskId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // --- Room Readiness ---

    @GetMapping("/readiness/{roomId}")
    public ResponseEntity<RoomReadinessDto> getReadiness(@PathVariable UUID roomId) {
        return ResponseEntity.ok(readinessUseCase.getReadiness(roomId));
    }

    @GetMapping("/readiness/status/{status}")
    public ResponseEntity<List<RoomReadinessDto>> findReadinessByStatus(@PathVariable ReadinessStatus status) {
        return ResponseEntity.ok(readinessUseCase.findByStatus(status));
    }

    @PostMapping("/readiness/{roomId}/mark-blocked")
    public ResponseEntity<RoomReadinessDto> markBlocked(@PathVariable UUID roomId,
                                                        @RequestParam String reason) {
        return ResponseEntity.ok(readinessUseCase.markBlocked(roomId, reason));
    }
}
