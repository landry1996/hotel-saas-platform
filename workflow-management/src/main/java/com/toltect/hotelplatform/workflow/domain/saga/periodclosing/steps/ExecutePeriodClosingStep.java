package com.toltect.hotelplatform.workflow.domain.saga.periodclosing.steps;

import com.toltect.hotelplatform.finance.application.command.ExecutePeriodClosingCommand;
import com.toltect.hotelplatform.finance.domain.port.in.AccountingPeriodClosingUseCase;
import com.toltect.hotelplatform.workflow.domain.saga.SagaStep;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class ExecutePeriodClosingStep implements SagaStep {

    private final AccountingPeriodClosingUseCase periodClosingUseCase;

    public ExecutePeriodClosingStep(AccountingPeriodClosingUseCase periodClosingUseCase) {
        this.periodClosingUseCase = periodClosingUseCase;
    }

    @Override
    public String name() { return "EXECUTE_PERIOD_CLOSING"; }

    @Override
    public void execute(Map<String, String> context) {
        UUID tenantId = UUID.fromString(context.get("tenantId"));
        UUID closingJobId = UUID.fromString(context.get("closingJobId"));

        var result = periodClosingUseCase.execute(new ExecutePeriodClosingCommand(tenantId, closingJobId));
        context.put("closingFinalStatus", result.status());
    }

    @Override
    public void compensate(Map<String, String> context) {}
}
