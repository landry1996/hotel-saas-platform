package com.toltect.hotelplatform.event.domain.port.out;

import com.toltect.hotelplatform.event.domain.model.HotelEvent;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadHotelEventPort {
    Optional<HotelEvent> loadById(UUID id);
    List<HotelEvent> loadAll();
}
