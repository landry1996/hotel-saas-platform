package com.toltect.hotelplatform.journey.domain.port.out;

import com.toltect.hotelplatform.journey.domain.model.RoomServiceOrder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadRoomServiceOrderPort {
    Optional<RoomServiceOrder> loadById(UUID orderId);
    List<RoomServiceOrder> loadByReservationId(UUID reservationId);
}
