package com.toltect.hotelplatform.restaurant.domain.port.out;

import com.toltect.hotelplatform.restaurant.domain.model.DiningTable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadDiningTablePort {
    Optional<DiningTable> loadById(UUID id);
    List<DiningTable> loadAll();
}
