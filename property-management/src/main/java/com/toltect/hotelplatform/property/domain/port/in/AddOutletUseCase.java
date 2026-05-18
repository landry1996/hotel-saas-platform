package com.toltect.hotelplatform.property.domain.port.in;

import com.toltect.hotelplatform.property.application.command.AddOutletCommand;
import com.toltect.hotelplatform.property.application.dto.OutletDto;

public interface AddOutletUseCase {
    OutletDto add(AddOutletCommand command);
}
