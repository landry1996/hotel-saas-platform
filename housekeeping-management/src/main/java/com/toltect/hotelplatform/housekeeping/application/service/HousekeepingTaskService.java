package com.toltect.hotelplatform.housekeeping.application.service;

import com.toltect.hotelplatform.housekeeping.application.command.AssignTaskCommand;
import com.toltect.hotelplatform.housekeeping.application.command.CompleteTaskCommand;
import com.toltect.hotelplatform.housekeeping.application.command.CreateHousekeepingTaskCommand;
import com.toltect.hotelplatform.housekeeping.application.dto.HousekeepingTaskDto;
import com.toltect.hotelplatform.housekeeping.domain.event.HousekeepingTaskCompletedEvent;
import com.toltect.hotelplatform.housekeeping.domain.event.HousekeepingTaskCreatedEvent;
import com.toltect.hotelplatform.housekeeping.domain.model.HousekeepingTask;
import com.toltect.hotelplatform.housekeeping.domain.model.ReadinessStatus;
import com.toltect.hotelplatform.housekeeping.domain.model.RoomReadiness;
import com.toltect.hotelplatform.housekeeping.domain.model.TaskStatus;
import com.toltect.hotelplatform.housekeeping.domain.port.in.*;
import com.toltect.hotelplatform.housekeeping.domain.port.out.LoadHousekeepingTaskPort;
import com.toltect.hotelplatform.housekeeping.domain.port.out.LoadRoomReadinessPort;
import com.toltect.hotelplatform.housekeeping.domain.port.out.SaveHousekeepingTaskPort;
import com.toltect.hotelplatform.housekeeping.domain.port.out.SaveRoomReadinessPort;
import com.toltect.hotelplatform.shared.kernel.exception.BusinessException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class HousekeepingTaskService implements
        CreateHousekeepingTaskUseCase,
        AssignHousekeepingTaskUseCase,
        StartHousekeepingTaskUseCase,
        CompleteHousekeepingTaskUseCase,
        HousekeepingQueryUseCase {

    private final SaveHousekeepingTaskPort savePort;
    private final LoadHousekeepingTaskPort loadPort;
    private final SaveRoomReadinessPort saveReadinessPort;
    private final LoadRoomReadinessPort loadReadinessPort;
    private final ApplicationEventPublisher eventPublisher;

    public HousekeepingTaskService(SaveHousekeepingTaskPort savePort,
                                   LoadHousekeepingTaskPort loadPort,
                                   SaveRoomReadinessPort saveReadinessPort,
                                   LoadRoomReadinessPort loadReadinessPort,
                                   ApplicationEventPublisher eventPublisher) {
        this.savePort = savePort;
        this.loadPort = loadPort;
        this.saveReadinessPort = saveReadinessPort;
        this.loadReadinessPort = loadReadinessPort;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public HousekeepingTaskDto createTask(CreateHousekeepingTaskCommand cmd) {
        OffsetDateTime now = OffsetDateTime.now();
        HousekeepingTask task = new HousekeepingTask(
                UUID.randomUUID(), cmd.roomId(), cmd.type(), cmd.priority(),
                TaskStatus.PENDING, null, cmd.scheduledAt(),
                null, null, cmd.notes(), now, now);
        HousekeepingTask saved = savePort.save(task);
        eventPublisher.publishEvent(new HousekeepingTaskCreatedEvent(
                saved.id(), saved.roomId(), saved.type(), Instant.now()));
        return toDto(saved);
    }

    @Override
    public HousekeepingTaskDto assignTask(AssignTaskCommand cmd) {
        HousekeepingTask task = requireTask(cmd.taskId());
        HousekeepingTask updated = new HousekeepingTask(
                task.id(), task.roomId(), task.type(), task.priority(),
                TaskStatus.ASSIGNED, cmd.staffId(), task.scheduledAt(),
                task.startedAt(), task.completedAt(), task.notes(),
                task.createdAt(), OffsetDateTime.now());
        return toDto(savePort.save(updated));
    }

    @Override
    public HousekeepingTaskDto startTask(UUID taskId) {
        HousekeepingTask task = requireTask(taskId);
        OffsetDateTime now = OffsetDateTime.now();
        HousekeepingTask updated = new HousekeepingTask(
                task.id(), task.roomId(), task.type(), task.priority(),
                TaskStatus.IN_PROGRESS, task.assignedStaffId(), task.scheduledAt(),
                now, null, task.notes(), task.createdAt(), now);
        updateReadiness(task.roomId(), ReadinessStatus.CLEANING, taskId, null, null);
        return toDto(savePort.save(updated));
    }

    @Override
    public HousekeepingTaskDto completeTask(CompleteTaskCommand cmd) {
        HousekeepingTask task = requireTask(cmd.taskId());
        OffsetDateTime now = OffsetDateTime.now();
        String notes = cmd.completionNotes() != null ? cmd.completionNotes() : task.notes();
        HousekeepingTask updated = new HousekeepingTask(
                task.id(), task.roomId(), task.type(), task.priority(),
                TaskStatus.DONE, task.assignedStaffId(), task.scheduledAt(),
                task.startedAt(), now, notes, task.createdAt(), now);
        HousekeepingTask saved = savePort.save(updated);
        updateReadiness(task.roomId(), ReadinessStatus.INSPECTING, cmd.taskId(), null, null);
        eventPublisher.publishEvent(new HousekeepingTaskCompletedEvent(
                saved.id(), saved.roomId(), saved.assignedStaffId(), Instant.now()));
        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<HousekeepingTaskDto> findTaskById(UUID id) {
        return loadPort.loadById(id).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HousekeepingTaskDto> findTasksByRoom(UUID roomId) {
        return loadPort.loadByRoomId(roomId).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HousekeepingTaskDto> findTasksByStaff(UUID staffId) {
        return loadPort.loadByAssignedStaffId(staffId).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HousekeepingTaskDto> findTasksByStatus(TaskStatus status) {
        return loadPort.loadByStatus(status).stream().map(this::toDto).toList();
    }

    private HousekeepingTask requireTask(UUID taskId) {
        return loadPort.loadById(taskId)
                .orElseThrow(() -> new BusinessException("Housekeeping task not found: " + taskId));
    }

    private void updateReadiness(UUID roomId, ReadinessStatus status,
                                  UUID lastTaskId, UUID lastInspectionId, String blockedReason) {
        RoomReadiness current = loadReadinessPort.loadByRoomId(roomId)
                .orElse(new RoomReadiness(roomId, status, lastTaskId, lastInspectionId, blockedReason, OffsetDateTime.now()));
        RoomReadiness updated = new RoomReadiness(
                roomId, status,
                lastTaskId != null ? lastTaskId : current.lastTaskId(),
                lastInspectionId != null ? lastInspectionId : current.lastInspectionId(),
                blockedReason, OffsetDateTime.now());
        saveReadinessPort.save(updated);
    }

    private HousekeepingTaskDto toDto(HousekeepingTask t) {
        return new HousekeepingTaskDto(t.id(), t.roomId(), t.type(), t.priority(), t.status(),
                t.assignedStaffId(), t.scheduledAt(), t.startedAt(), t.completedAt(),
                t.notes(), t.createdAt(), t.updatedAt());
    }
}
