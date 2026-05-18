package com.toltect.hotelplatform.serviceops.domain.port.in;

import com.toltect.hotelplatform.serviceops.application.command.CreateServiceRequestCommand;
import com.toltect.hotelplatform.serviceops.application.dto.ServiceRequestDto;

public interface CreateServiceRequestUseCase {
    ServiceRequestDto createRequest(CreateServiceRequestCommand command);
}
