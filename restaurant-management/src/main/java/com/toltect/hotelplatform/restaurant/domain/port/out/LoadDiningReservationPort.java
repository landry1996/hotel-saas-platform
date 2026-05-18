package com.toltect.hotelplatform.restaurant.domain.port.out;

import com.toltect.hotelplatform.restaurant.domain.model.DiningReservation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadDiningReservationPort {
    Optional<DiningReservation> loadById(UUID id);
    List<DiningReservation> loadAll();
}
