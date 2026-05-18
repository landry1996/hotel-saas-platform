package com.toltect.hotelplatform.finance.infrastructure.web;

import com.toltect.hotelplatform.finance.application.command.ExecutePeriodClosingCommand;
import com.toltect.hotelplatform.finance.application.command.StartPeriodClosingCommand;
import com.toltect.hotelplatform.finance.application.dto.PeriodClosingDto;
import com.toltect.hotelplatform.finance.domain.port.in.AccountingPeriodClosingUseCase;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/finance/period-closing")
public class FinanceClosingController {
    private final AccountingPeriodClosingUseCase useCase;
    public FinanceClosingController(AccountingPeriodClosingUseCase useCase) { this.useCase = useCase; }
    @PostMapping("/start") public PeriodClosingDto start(@RequestBody StartPeriodClosingCommand command) { return useCase.start(command); }
    @PostMapping("/execute") public PeriodClosingDto execute(@RequestBody ExecutePeriodClosingCommand command) { return useCase.execute(command); }
}
