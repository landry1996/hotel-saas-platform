package com.toltect.hotelplatform.booking.domain.port.out;

import com.toltect.hotelplatform.booking.domain.model.Reservation;

public interface SaveReservationPort {
    Reservation save(Reservation reservation);
}
