package com.toltect.hotelplatform.housekeeping.application.service;

import com.toltect.hotelplatform.housekeeping.application.dto.RoomReadinessDto;
import com.toltect.hotelplatform.housekeeping.domain.model.ReadinessStatus;
import com.toltect.hotelplatform.housekeeping.domain.model.RoomReadiness;
import com.toltect.hotelplatform.housekeeping.domain.port.in.RoomReadinessUseCase;
import com.toltect.hotelplatform.housekeeping.domain.port.out.LoadRoomReadinessPort;
import com.toltect.hotelplatform.housekeeping.domain.port.out.SaveRoomReadinessPort;
import com.toltect.hotelplatform.inventory.application.command.UpdateRoomStatusCommand;
import com.toltect.hotelplatform.inventory.domain.model.RoomStatus;
import com.toltect.hotelplatform.inventory.domain.port.in.UpdateRoomStatusUseCase;
import com.toltect.hotelplatform.shared.kernel.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class RoomReadinessService implements RoomReadinessUseCase {

    private final SaveRoomReadinessPort savePort;
    private final LoadRoomReadinessPort loadPort;
    private final UpdateRoomStatusUseCase updateRoomStatus;

    public RoomReadinessService(SaveRoomReadinessPort savePort,
                                LoadRoomReadinessPort loadPort,
                                UpdateRoomStatusUseCase updateRoomStatus) {
        this.savePort = savePort;
        this.loadPort = loadPort;
        this.updateRoomStatus = updateRoomStatus;
    }

    @Override
    @Transactional(readOnly = true)
    public RoomReadinessDto getReadiness(UUID roomId) {
        return loadPort.loadByRoomId(roomId)
                .map(this::toDto)
                .orElseThrow(() -> new BusinessException("No readiness record for room: " + roomId));
    }

    @Override
    public RoomReadinessDto markDirty(UUID roomId) {
        RoomReadiness r = upsert(roomId, ReadinessStatus.DIRTY, null, null, null);
        updateRoomStatus.updateStatus(new UpdateRoomStatusCommand(roomId, RoomStatus.CLEANING));
        return toDto(r);
    }

    @Override
    public RoomReadinessDto markReady(UUID roomId, UUID lastTaskId, UUID lastInspectionId) {
        RoomReadiness r = upsert(roomId, ReadinessStatus.READY, lastTaskId, lastInspectionId, null);
        updateRoomStatus.updateStatus(new UpdateRoomStatusCommand(roomId, RoomStatus.AVAILABLE));
        return toDto(r);
    }

    @Override
    public RoomReadinessDto markBlocked(UUID roomId, String reason) {
        RoomReadiness r = upsert(roomId, ReadinessStatus.BLOCKED, null, null, reason);
        updateRoomStatus.updateStatus(new UpdateRoomStatusCommand(roomId, RoomStatus.OUT_OF_ORDER));
        return toDto(r);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomReadinessDto> findByStatus(ReadinessStatus status) {
        return loadPort.loadByStatus(status).stream().map(this::toDto).toList();
    }

    private RoomReadiness upsert(UUID roomId, ReadinessStatus status,
                                  UUID lastTaskId, UUID lastInspectionId, String blockedReason) {
        RoomReadiness existing = loadPort.loadByRoomId(roomId).orElse(null);
        RoomReadiness updated = new RoomReadiness(
                roomId, status,
                lastTaskId != null ? lastTaskId : (existing != null ? existing.lastTaskId() : null),
                lastInspectionId != null ? lastInspectionId : (existing != null ? existing.lastInspectionId() : null),
                blockedReason, OffsetDateTime.now());
        return savePort.save(updated);
    }

    private RoomReadinessDto toDto(RoomReadiness r) {
        return new RoomReadinessDto(r.roomId(), r.status(), r.lastTaskId(),
                r.lastInspectionId(), r.blockedReason(), r.updatedAt());
    }
}
