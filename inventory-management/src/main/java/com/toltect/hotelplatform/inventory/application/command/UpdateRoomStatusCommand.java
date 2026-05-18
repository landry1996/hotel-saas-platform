package com.toltect.hotelplatform.inventory.application.command;

import com.toltect.hotelplatform.inventory.domain.model.RoomStatus;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record UpdateRoomStatusCommand(
        @NotNull UUID roomId,
        @NotNull RoomStatus newStatus
) {}
