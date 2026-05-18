package com.toltect.hotelplatform.property.domain.port.in;

import com.toltect.hotelplatform.property.application.command.RegisterPropertyCommand;
import com.toltect.hotelplatform.property.application.dto.PropertyDto;

public interface RegisterPropertyUseCase {
    PropertyDto register(RegisterPropertyCommand command);
}
