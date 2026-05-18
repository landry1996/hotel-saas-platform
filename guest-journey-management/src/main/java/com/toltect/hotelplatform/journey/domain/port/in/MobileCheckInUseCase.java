package com.toltect.hotelplatform.journey.domain.port.in;

import com.toltect.hotelplatform.journey.application.command.SubmitMobileCheckInCommand;
import com.toltect.hotelplatform.journey.application.dto.DigitalCheckInDto;

import java.util.UUID;

public interface MobileCheckInUseCase {
    DigitalCheckInDto submitCheckIn(SubmitMobileCheckInCommand command);
    DigitalCheckInDto confirmCheckIn(UUID checkInId);
    DigitalCheckInDto cancelCheckIn(UUID checkInId);
}
