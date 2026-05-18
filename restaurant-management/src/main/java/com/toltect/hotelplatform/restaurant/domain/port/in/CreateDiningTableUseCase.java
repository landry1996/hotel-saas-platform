package com.toltect.hotelplatform.restaurant.domain.port.in;

import com.toltect.hotelplatform.restaurant.application.command.CreateDiningTableCommand;
import com.toltect.hotelplatform.restaurant.application.dto.DiningTableDto;

public interface CreateDiningTableUseCase {
    DiningTableDto createTable(CreateDiningTableCommand command);
}
