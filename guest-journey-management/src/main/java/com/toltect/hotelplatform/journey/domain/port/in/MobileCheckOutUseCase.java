package com.toltect.hotelplatform.journey.domain.port.in;

import com.toltect.hotelplatform.journey.application.command.RequestMobileCheckOutCommand;
import com.toltect.hotelplatform.journey.application.dto.DigitalCheckOutDto;

import java.util.UUID;

public interface MobileCheckOutUseCase {
    DigitalCheckOutDto requestCheckOut(RequestMobileCheckOutCommand command);
    DigitalCheckOutDto confirmCheckOut(UUID checkOutId);
}
