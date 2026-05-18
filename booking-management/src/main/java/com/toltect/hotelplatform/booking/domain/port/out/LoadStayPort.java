package com.toltect.hotelplatform.booking.domain.port.out;

import com.toltect.hotelplatform.booking.domain.model.Stay;

import java.util.Optional;
import java.util.UUID;

public interface LoadStayPort {
    Optional<Stay> loadByReservationId(UUID reservationId);
}
