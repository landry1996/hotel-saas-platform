package com.toltect.hotelplatform.journey.domain.port.out;

import com.toltect.hotelplatform.journey.domain.model.DigitalCheckOut;

import java.util.Optional;
import java.util.UUID;

public interface LoadDigitalCheckOutPort {
    Optional<DigitalCheckOut> loadById(UUID checkOutId);
    Optional<DigitalCheckOut> loadByReservationId(UUID reservationId);
}
