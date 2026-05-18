package com.toltect.hotelplatform.journey.domain.port.in;

import com.toltect.hotelplatform.journey.application.command.PlaceRoomServiceOrderCommand;
import com.toltect.hotelplatform.journey.application.dto.RoomServiceOrderDto;

import java.util.UUID;

public interface RoomServiceUseCase {
    RoomServiceOrderDto placeOrder(PlaceRoomServiceOrderCommand command);
    RoomServiceOrderDto confirmOrder(UUID orderId);
    RoomServiceOrderDto markDelivered(UUID orderId);
    RoomServiceOrderDto cancelOrder(UUID orderId);
}
