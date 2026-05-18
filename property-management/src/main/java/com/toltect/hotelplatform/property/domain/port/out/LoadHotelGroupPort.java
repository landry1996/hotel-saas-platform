package com.toltect.hotelplatform.property.domain.port.out;

import com.toltect.hotelplatform.property.domain.model.HotelGroup;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadHotelGroupPort {
    Optional<HotelGroup> loadById(UUID id);
    Optional<HotelGroup> loadByCode(String code);
    List<HotelGroup> loadAll();
}
