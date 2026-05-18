package com.toltect.hotelplatform.workflow.domain.port.in;

import com.toltect.hotelplatform.workflow.application.command.StartBookingCancellationSagaCommand;
import com.toltect.hotelplatform.workflow.application.dto.SagaInstanceDto;

public interface StartBookingCancellationSagaUseCase {
    SagaInstanceDto start(StartBookingCancellationSagaCommand command);
}
