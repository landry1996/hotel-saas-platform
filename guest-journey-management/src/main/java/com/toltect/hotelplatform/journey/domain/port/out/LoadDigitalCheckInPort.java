package com.toltect.hotelplatform.journey.domain.port.out;

import com.toltect.hotelplatform.journey.domain.model.DigitalCheckIn;

import java.util.Optional;
import java.util.UUID;

public interface LoadDigitalCheckInPort {
    Optional<DigitalCheckIn> loadById(UUID checkInId);
    Optional<DigitalCheckIn> loadByReservationId(UUID reservationId);
}
