package com.toltect.hotelplatform.workflow.domain.port.in;

import com.toltect.hotelplatform.workflow.application.command.StartPeriodClosingSagaCommand;
import com.toltect.hotelplatform.workflow.application.dto.SagaInstanceDto;

public interface StartPeriodClosingSagaUseCase {
    SagaInstanceDto start(StartPeriodClosingSagaCommand command);
}
