package com.toltect.hotelplatform.finance.infrastructure.strategy;

import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodCloseJob;
import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodCloseStatus;
import com.toltect.hotelplatform.finance.domain.strategy.ClosingStepStrategy;

import java.time.Instant;

public class ValidateNoPendingPostingStepStrategy implements ClosingStepStrategy {
    @Override
    public AccountingPeriodCloseJob apply(AccountingPeriodCloseJob job) {
        return new AccountingPeriodCloseJob(job.id(), job.periodId(), AccountingPeriodCloseStatus.STARTED, job.startedAt(), null, job.requestedBy(), null, job.version());
    }
}
