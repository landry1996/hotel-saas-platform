package com.toltect.hotelplatform.workflow.domain.saga.periodclosing.steps;

import com.toltect.hotelplatform.finance.domain.port.in.FinanceQueryUseCase;
import com.toltect.hotelplatform.workflow.domain.saga.SagaStep;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;

@Component
public class GenerateTrialBalanceStep implements SagaStep {

    private final FinanceQueryUseCase financeQueryUseCase;

    public GenerateTrialBalanceStep(FinanceQueryUseCase financeQueryUseCase) {
        this.financeQueryUseCase = financeQueryUseCase;
    }

    @Override
    public String name() { return "GENERATE_TRIAL_BALANCE"; }

    @Override
    public void execute(Map<String, String> context) {
        LocalDate from = LocalDate.parse(context.getOrDefault("periodFrom", LocalDate.now().withDayOfMonth(1).toString()));
        LocalDate to = LocalDate.parse(context.getOrDefault("periodTo", LocalDate.now().toString()));

        var trialBalance = financeQueryUseCase.generateTrialBalance(from, to);
        context.put("trialBalanceGenerated", "true");

        var lines = trialBalance.lines();
        java.math.BigDecimal totalDebit = lines.stream()
                .map(l -> l.debit() != null ? l.debit() : java.math.BigDecimal.ZERO)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        java.math.BigDecimal totalCredit = lines.stream()
                .map(l -> l.credit() != null ? l.credit() : java.math.BigDecimal.ZERO)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        context.put("trialBalanceTotalDebit", totalDebit.toPlainString());
        context.put("trialBalanceTotalCredit", totalCredit.toPlainString());
    }

    @Override
    public void compensate(Map<String, String> context) {}
}
