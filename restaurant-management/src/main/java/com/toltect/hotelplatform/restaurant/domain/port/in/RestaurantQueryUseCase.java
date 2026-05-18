package com.toltect.hotelplatform.restaurant.domain.port.in;

import com.toltect.hotelplatform.restaurant.application.dto.DiningReservationDto;
import com.toltect.hotelplatform.restaurant.application.dto.DiningTableDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RestaurantQueryUseCase {
    Optional<DiningTableDto> getTableById(UUID id);
    List<DiningTableDto> listTables();
    List<DiningReservationDto> listReservations();
}
