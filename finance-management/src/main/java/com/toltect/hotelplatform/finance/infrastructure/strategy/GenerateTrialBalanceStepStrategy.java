package com.toltect.hotelplatform.finance.infrastructure.strategy;

import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodCloseJob;
import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodCloseStatus;
import com.toltect.hotelplatform.finance.domain.strategy.ClosingStepStrategy;

import java.time.Instant;

public class GenerateTrialBalanceStepStrategy implements ClosingStepStrategy {
    @Override
    public AccountingPeriodCloseJob apply(AccountingPeriodCloseJob job) {
        return new AccountingPeriodCloseJob(job.id(), job.periodId(), AccountingPeriodCloseStatus.TRIAL_BALANCE_GENERATED, job.startedAt(), null, job.requestedBy(), null, job.version());
    }
}
