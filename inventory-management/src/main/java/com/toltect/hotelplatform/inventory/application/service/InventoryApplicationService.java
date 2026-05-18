package com.toltect.hotelplatform.inventory.application.service;

import com.toltect.hotelplatform.inventory.application.command.CreateRoomCommand;
import com.toltect.hotelplatform.inventory.application.command.CreateRoomTypeCommand;
import com.toltect.hotelplatform.inventory.application.command.UpdateRoomStatusCommand;
import com.toltect.hotelplatform.inventory.application.dto.RoomDto;
import com.toltect.hotelplatform.inventory.application.dto.RoomTypeDto;
import com.toltect.hotelplatform.inventory.application.mapper.InventoryMapper;
import com.toltect.hotelplatform.inventory.domain.model.Room;
import com.toltect.hotelplatform.inventory.domain.model.RoomStatus;
import com.toltect.hotelplatform.inventory.domain.model.RoomType;
import com.toltect.hotelplatform.inventory.domain.port.in.CreateRoomTypeUseCase;
import com.toltect.hotelplatform.inventory.domain.port.in.CreateRoomUseCase;
import com.toltect.hotelplatform.inventory.domain.port.in.RoomAvailabilityUseCase;
import com.toltect.hotelplatform.inventory.domain.port.in.RoomLookupUseCase;
import com.toltect.hotelplatform.inventory.domain.port.in.UpdateRoomStatusUseCase;
import com.toltect.hotelplatform.inventory.domain.port.out.LoadRoomPort;
import com.toltect.hotelplatform.inventory.domain.port.out.LoadRoomTypePort;
import com.toltect.hotelplatform.inventory.domain.port.out.SaveRoomPort;
import com.toltect.hotelplatform.inventory.domain.port.out.SaveRoomTypePort;
import com.toltect.hotelplatform.shared.kernel.exception.BusinessException;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import com.toltect.hotelplatform.shared.kernel.ids.UuidGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class InventoryApplicationService implements CreateRoomTypeUseCase, CreateRoomUseCase, RoomLookupUseCase, RoomAvailabilityUseCase, UpdateRoomStatusUseCase {
    private final SaveRoomTypePort saveRoomTypePort;
    private final SaveRoomPort saveRoomPort;
    private final LoadRoomPort loadRoomPort;
    private final LoadRoomTypePort loadRoomTypePort;

    public InventoryApplicationService(SaveRoomTypePort saveRoomTypePort,
                                       SaveRoomPort saveRoomPort,
                                       LoadRoomPort loadRoomPort,
                                       LoadRoomTypePort loadRoomTypePort) {
        this.saveRoomTypePort = saveRoomTypePort;
        this.saveRoomPort = saveRoomPort;
        this.loadRoomPort = loadRoomPort;
        this.loadRoomTypePort = loadRoomTypePort;
    }

    @Override
    public RoomTypeDto createRoomType(CreateRoomTypeCommand command) {
        OffsetDateTime now = OffsetDateTime.now();
        RoomType roomType = new RoomType(UuidGenerator.newUuid(), command.codeType(), command.libelleType(), command.capaciteAdultes(),
                command.capaciteEnfants(), command.prixBase(), command.deviseBase(), true, now, now);
        return InventoryMapper.toDto(saveRoomTypePort.save(roomType));
    }

    @Override
    public RoomDto createRoom(CreateRoomCommand command) {
        loadRoomTypePort.loadById(command.roomTypeId()).orElseThrow(() -> new BusinessException("Type chambre introuvable."));
        OffsetDateTime now = OffsetDateTime.now();
        Room room = new Room(UuidGenerator.newUuid(), command.roomTypeId(), command.numeroChambre(), command.etage(), command.aile(), RoomStatus.AVAILABLE, now, now);
        return InventoryMapper.toDto(saveRoomPort.save(room));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RoomDto> findById(UUID roomId) {
        return loadRoomPort.loadById(roomId).map(InventoryMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomDto> findAll() {
        return loadRoomPort.loadAll().stream().map(InventoryMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isAvailable(UUID roomId, LocalDate arrivalDate, LocalDate departureDate) {
        var room = loadRoomPort.loadById(roomId).orElseThrow(() -> new BusinessException("Chambre introuvable."));
        return room.statut() == RoomStatus.AVAILABLE || room.statut() == RoomStatus.RESERVED;
    }

    @Override
    public RoomDto updateStatus(UpdateRoomStatusCommand command) {
        Room existing = loadRoomPort.loadById(command.roomId())
                .orElseThrow(() -> new NotFoundException("Chambre introuvable : " + command.roomId()));
        Room updated = new Room(existing.id(), existing.roomTypeId(), existing.numeroChambre(),
                existing.etage(), existing.aile(), command.newStatus(),
                existing.createdAt(), OffsetDateTime.now());
        return InventoryMapper.toDto(saveRoomPort.save(updated));
    }
}
