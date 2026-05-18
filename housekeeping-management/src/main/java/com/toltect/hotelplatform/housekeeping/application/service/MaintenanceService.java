package com.toltect.hotelplatform.housekeeping.application.service;

import com.toltect.hotelplatform.housekeeping.application.command.CreateMaintenanceRequestCommand;
import com.toltect.hotelplatform.housekeeping.application.command.ResolveMaintenanceRequestCommand;
import com.toltect.hotelplatform.housekeeping.application.dto.MaintenanceRequestDto;
import com.toltect.hotelplatform.housekeeping.domain.event.MaintenanceRequestCreatedEvent;
import com.toltect.hotelplatform.housekeeping.domain.model.MaintenancePriority;
import com.toltect.hotelplatform.housekeeping.domain.model.MaintenanceRequest;
import com.toltect.hotelplatform.housekeeping.domain.model.MaintenanceStatus;
import com.toltect.hotelplatform.housekeeping.domain.port.in.*;
import com.toltect.hotelplatform.housekeeping.domain.port.out.LoadMaintenanceRequestPort;
import com.toltect.hotelplatform.housekeeping.domain.port.out.SaveMaintenanceRequestPort;
import com.toltect.hotelplatform.inventory.application.command.UpdateRoomStatusCommand;
import com.toltect.hotelplatform.inventory.domain.model.RoomStatus;
import com.toltect.hotelplatform.inventory.domain.port.in.UpdateRoomStatusUseCase;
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
public class MaintenanceService implements
        CreateMaintenanceRequestUseCase,
        AssignMaintenanceRequestUseCase,
        ResolveMaintenanceRequestUseCase,
        MaintenanceQueryUseCase {

    private final SaveMaintenanceRequestPort savePort;
    private final LoadMaintenanceRequestPort loadPort;
    private final UpdateRoomStatusUseCase updateRoomStatus;
    private final ApplicationEventPublisher eventPublisher;

    public MaintenanceService(SaveMaintenanceRequestPort savePort,
                              LoadMaintenanceRequestPort loadPort,
                              UpdateRoomStatusUseCase updateRoomStatus,
                              ApplicationEventPublisher eventPublisher) {
        this.savePort = savePort;
        this.loadPort = loadPort;
        this.updateRoomStatus = updateRoomStatus;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public MaintenanceRequestDto createRequest(CreateMaintenanceRequestCommand cmd) {
        OffsetDateTime now = OffsetDateTime.now();
        MaintenanceRequest req = new MaintenanceRequest(
                UUID.randomUUID(), cmd.roomId(), cmd.reportedByStaffId(),
                cmd.type(), cmd.priority(), MaintenanceStatus.OPEN,
                cmd.description(), null, null, null, null, null, now, now);
        MaintenanceRequest saved = savePort.save(req);

        if (saved.priority() == MaintenancePriority.CRITICAL) {
            updateRoomStatus.updateStatus(new UpdateRoomStatusCommand(saved.roomId(), RoomStatus.MAINTENANCE));
        }
        eventPublisher.publishEvent(new MaintenanceRequestCreatedEvent(
                saved.id(), saved.roomId(), saved.priority(), Instant.now()));
        return toDto(saved);
    }

    @Override
    public MaintenanceRequestDto assignRequest(UUID requestId, UUID technicianId) {
        MaintenanceRequest req = requireRequest(requestId);
        MaintenanceRequest updated = new MaintenanceRequest(
                req.id(), req.roomId(), req.reportedByStaffId(),
                req.type(), req.priority(), MaintenanceStatus.ASSIGNED,
                req.description(), technicianId, req.scheduledAt(),
                req.resolvedAt(), req.resolution(), req.iotAlertRef(),
                req.createdAt(), OffsetDateTime.now());
        return toDto(savePort.save(updated));
    }

    @Override
    public MaintenanceRequestDto resolveRequest(ResolveMaintenanceRequestCommand cmd) {
        MaintenanceRequest req = requireRequest(cmd.requestId());
        OffsetDateTime now = OffsetDateTime.now();
        MaintenanceRequest updated = new MaintenanceRequest(
                req.id(), req.roomId(), req.reportedByStaffId(),
                req.type(), req.priority(), MaintenanceStatus.RESOLVED,
                req.description(), req.assignedTechnicianId(), req.scheduledAt(),
                now, cmd.resolution(), req.iotAlertRef(),
                req.createdAt(), now);
        MaintenanceRequest saved = savePort.save(updated);
        if (cmd.markRoomAvailable()) {
            updateRoomStatus.updateStatus(new UpdateRoomStatusCommand(saved.roomId(), RoomStatus.AVAILABLE));
        }
        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MaintenanceRequestDto> findById(UUID id) {
        return loadPort.loadById(id).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceRequestDto> findByRoom(UUID roomId) {
        return loadPort.loadByRoomId(roomId).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceRequestDto> findByStatus(MaintenanceStatus status) {
        return loadPort.loadByStatus(status).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceRequestDto> findByTechnician(UUID technicianId) {
        return loadPort.loadByAssignedTechnicianId(technicianId).stream().map(this::toDto).toList();
    }

    private MaintenanceRequest requireRequest(UUID id) {
        return loadPort.loadById(id)
                .orElseThrow(() -> new BusinessException("Maintenance request not found: " + id));
    }

    private MaintenanceRequestDto toDto(MaintenanceRequest r) {
        return new MaintenanceRequestDto(r.id(), r.roomId(), r.reportedByStaffId(),
                r.type(), r.priority(), r.status(), r.description(),
                r.assignedTechnicianId(), r.scheduledAt(), r.resolvedAt(),
                r.resolution(), r.iotAlertRef(), r.createdAt(), r.updatedAt());
    }
}
