package com.toltect.hotelplatform.finance.domain.port.in;

import com.toltect.hotelplatform.finance.application.command.ExecutePeriodClosingCommand;
import com.toltect.hotelplatform.finance.application.command.StartPeriodClosingCommand;
import com.toltect.hotelplatform.finance.application.dto.PeriodClosingDto;

public interface AccountingPeriodClosingUseCase {
    PeriodClosingDto start(StartPeriodClosingCommand command);
    PeriodClosingDto execute(ExecutePeriodClosingCommand command);
}
