package com.toltect.hotelplatform.inventory.domain.port.in;

import com.toltect.hotelplatform.inventory.application.dto.RoomDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoomLookupUseCase {
    Optional<RoomDto> findById(UUID roomId);
    List<RoomDto> findAll();
}
