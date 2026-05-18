package com.toltect.hotelplatform.event.domain.port.in;

import com.toltect.hotelplatform.event.application.dto.HotelEventDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventQueryUseCase {
    Optional<HotelEventDto> findById(UUID id);
    List<HotelEventDto> listAll();
}
