package com.toltect.hotelplatform.housekeeping.application.service;

import com.toltect.hotelplatform.housekeeping.application.command.SubmitInspectionCommand;
import com.toltect.hotelplatform.housekeeping.application.dto.ChecklistItemDto;
import com.toltect.hotelplatform.housekeeping.application.dto.InspectionChecklistDto;
import com.toltect.hotelplatform.housekeeping.domain.event.RoomReadyEvent;
import com.toltect.hotelplatform.housekeeping.domain.model.*;
import com.toltect.hotelplatform.housekeeping.domain.port.in.RoomReadinessUseCase;
import com.toltect.hotelplatform.housekeeping.domain.port.in.SubmitInspectionUseCase;
import com.toltect.hotelplatform.housekeeping.domain.port.out.LoadHousekeepingTaskPort;
import com.toltect.hotelplatform.housekeeping.domain.port.out.LoadInspectionChecklistPort;
import com.toltect.hotelplatform.housekeeping.domain.port.out.SaveInspectionChecklistPort;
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
public class InspectionService implements SubmitInspectionUseCase {

    private final SaveInspectionChecklistPort savePort;
    private final LoadInspectionChecklistPort loadPort;
    private final LoadHousekeepingTaskPort loadTaskPort;
    private final RoomReadinessUseCase readinessUseCase;
    private final ApplicationEventPublisher eventPublisher;

    public InspectionService(SaveInspectionChecklistPort savePort,
                             LoadInspectionChecklistPort loadPort,
                             LoadHousekeepingTaskPort loadTaskPort,
                             RoomReadinessUseCase readinessUseCase,
                             ApplicationEventPublisher eventPublisher) {
        this.savePort = savePort;
        this.loadPort = loadPort;
        this.loadTaskPort = loadTaskPort;
        this.readinessUseCase = readinessUseCase;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public InspectionChecklistDto submitInspection(SubmitInspectionCommand cmd) {
        HousekeepingTask task = loadTaskPort.loadById(cmd.taskId())
                .orElseThrow(() -> new BusinessException("Task not found: " + cmd.taskId()));

        List<ChecklistItem> items = cmd.items().stream()
                .map(i -> new ChecklistItem(i.code(), i.description(), i.passed(), i.note()))
                .toList();

        boolean allPassed = items.stream().allMatch(ChecklistItem::passed);
        InspectionStatus status = allPassed ? InspectionStatus.PASSED : InspectionStatus.FAILED;
        OffsetDateTime now = OffsetDateTime.now();

        InspectionChecklist checklist = new InspectionChecklist(
                UUID.randomUUID(), cmd.taskId(), cmd.inspectorId(),
                items, status, now, cmd.remarks(), now);
        InspectionChecklist saved = savePort.save(checklist);

        if (allPassed) {
            markRoomReady(task.roomId(), task.id(), saved.id());
        }
        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<InspectionChecklistDto> findByTaskId(UUID taskId) {
        return loadPort.loadByTaskId(taskId).map(this::toDto);
    }

    private void markRoomReady(UUID roomId, UUID taskId, UUID inspectionId) {
        readinessUseCase.markReady(roomId, taskId, inspectionId);
        eventPublisher.publishEvent(new RoomReadyEvent(roomId, inspectionId, Instant.now()));
    }

    private InspectionChecklistDto toDto(InspectionChecklist c) {
        List<ChecklistItemDto> items = c.items().stream()
                .map(i -> new ChecklistItemDto(i.code(), i.description(), i.passed(), i.note()))
                .toList();
        return new InspectionChecklistDto(c.id(), c.taskId(), c.inspectorId(),
                items, c.status(), c.completedAt(), c.remarks(), c.createdAt());
    }
}
