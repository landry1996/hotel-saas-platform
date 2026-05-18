package com.toltect.hotelplatform.booking.domain.port.out;

import java.time.LocalDate;
import java.util.UUID;

public interface ReservationConflictCheckPort {
    boolean existsActiveReservationConflict(UUID roomId, LocalDate arrivalDate, LocalDate departureDate);
}
