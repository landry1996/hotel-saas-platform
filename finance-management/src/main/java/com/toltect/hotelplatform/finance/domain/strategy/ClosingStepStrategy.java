package com.toltect.hotelplatform.finance.domain.strategy;

import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodCloseJob;

public interface ClosingStepStrategy {
    AccountingPeriodCloseJob apply(AccountingPeriodCloseJob job);
}
