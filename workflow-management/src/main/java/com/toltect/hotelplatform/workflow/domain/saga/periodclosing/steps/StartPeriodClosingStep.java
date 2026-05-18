package com.toltect.hotelplatform.workflow.domain.saga.periodclosing.steps;

import com.toltect.hotelplatform.finance.application.command.StartPeriodClosingCommand;
import com.toltect.hotelplatform.finance.domain.port.in.AccountingPeriodClosingUseCase;
import com.toltect.hotelplatform.workflow.domain.saga.SagaStep;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class StartPeriodClosingStep implements SagaStep {

    private final AccountingPeriodClosingUseCase periodClosingUseCase;

    public StartPeriodClosingStep(AccountingPeriodClosingUseCase periodClosingUseCase) {
        this.periodClosingUseCase = periodClosingUseCase;
    }

    @Override
    public String name() { return "START_PERIOD_CLOSING"; }

    @Override
    public void execute(Map<String, String> context) {
        UUID tenantId = UUID.fromString(context.get("tenantId"));
        UUID periodId = UUID.fromString(context.get("periodId"));
        UUID requestedBy = UUID.fromString(context.get("requestedBy"));

        var closing = periodClosingUseCase.start(new StartPeriodClosingCommand(tenantId, periodId, requestedBy));
        context.put("closingJobId", closing.id().toString());
        context.put("closingStatus", closing.status());
    }

    @Override
    public void compensate(Map<String, String> context) {
        // Period closing start cannot be rolled back automatically
    }
}
