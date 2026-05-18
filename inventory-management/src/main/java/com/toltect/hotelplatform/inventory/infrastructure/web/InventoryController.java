package com.toltect.hotelplatform.inventory.infrastructure.web;

import com.toltect.hotelplatform.inventory.application.command.CreateRoomCommand;
import com.toltect.hotelplatform.inventory.application.command.CreateRoomTypeCommand;
import com.toltect.hotelplatform.inventory.application.command.UpdateRoomStatusCommand;
import com.toltect.hotelplatform.inventory.application.dto.RoomDto;
import com.toltect.hotelplatform.inventory.application.dto.RoomTypeDto;
import com.toltect.hotelplatform.inventory.domain.model.RoomStatus;
import com.toltect.hotelplatform.inventory.domain.port.in.CreateRoomTypeUseCase;
import com.toltect.hotelplatform.inventory.domain.port.in.CreateRoomUseCase;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import com.toltect.hotelplatform.inventory.domain.port.in.RoomLookupUseCase;
import com.toltect.hotelplatform.inventory.domain.port.in.UpdateRoomStatusUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    private final CreateRoomTypeUseCase createRoomTypeUseCase;
    private final CreateRoomUseCase createRoomUseCase;
    private final RoomLookupUseCase roomLookupUseCase;
    private final UpdateRoomStatusUseCase updateRoomStatusUseCase;

    public InventoryController(CreateRoomTypeUseCase createRoomTypeUseCase,
                               CreateRoomUseCase createRoomUseCase,
                               RoomLookupUseCase roomLookupUseCase,
                               UpdateRoomStatusUseCase updateRoomStatusUseCase) {
        this.createRoomTypeUseCase = createRoomTypeUseCase;
        this.createRoomUseCase = createRoomUseCase;
        this.roomLookupUseCase = roomLookupUseCase;
        this.updateRoomStatusUseCase = updateRoomStatusUseCase;
    }

    @PostMapping("/room-types")
    @ResponseStatus(HttpStatus.CREATED)
    public RoomTypeDto createRoomType(@Valid @RequestBody CreateRoomTypeCommand command) {
        return createRoomTypeUseCase.createRoomType(command);
    }

    @PostMapping("/rooms")
    @ResponseStatus(HttpStatus.CREATED)
    public RoomDto createRoom(@Valid @RequestBody CreateRoomCommand command) {
        return createRoomUseCase.createRoom(command);
    }

    @GetMapping("/rooms")
    public List<RoomDto> listRooms() {
        return roomLookupUseCase.findAll();
    }

    @GetMapping("/rooms/{roomId}")
    public RoomDto byId(@PathVariable UUID roomId) {
        return roomLookupUseCase.findById(roomId).orElseThrow(() -> new NotFoundException("Room not found: " + roomId));
    }

    @PatchMapping("/rooms/{roomId}/status")
    public RoomDto updateStatus(@PathVariable UUID roomId, @RequestParam @Valid RoomStatus status) {
        return updateRoomStatusUseCase.updateStatus(new UpdateRoomStatusCommand(roomId, status));
    }
}
