package com.toltect.hotelplatform.journey.application.command;

import com.toltect.hotelplatform.journey.application.dto.RoomServiceItemDto;

import java.util.List;
import java.util.UUID;

public record PlaceRoomServiceOrderCommand(
        UUID guestId,
        UUID roomId,
        UUID reservationId,
        List<RoomServiceItemDto> items,
        String deliveryNotes
) {}
