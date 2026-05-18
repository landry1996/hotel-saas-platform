package com.toltect.hotelplatform.workflow.domain.port.in;

import com.toltect.hotelplatform.workflow.application.command.StartCheckInSagaCommand;
import com.toltect.hotelplatform.workflow.application.dto.SagaInstanceDto;

public interface StartCheckInSagaUseCase {
    SagaInstanceDto start(StartCheckInSagaCommand command);
}
