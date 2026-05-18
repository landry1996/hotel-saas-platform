package com.toltect.hotelplatform.restaurant.domain.port.out;

import com.toltect.hotelplatform.restaurant.domain.model.DiningReservation;

public interface SaveDiningReservationPort {
    DiningReservation save(DiningReservation reservation);
}
