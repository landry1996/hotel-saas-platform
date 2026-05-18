package com.toltect.hotelplatform.inventory.domain.port.in;

import java.time.LocalDate;
import java.util.UUID;

public interface RoomAvailabilityUseCase {
    boolean isAvailable(UUID roomId, LocalDate arrivalDate, LocalDate departureDate);
}
