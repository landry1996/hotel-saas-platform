package com.toltect.hotelplatform.finance.domain.port.out;

import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodCloseJob;

public interface SaveAccountingPeriodCloseJobPort {
    AccountingPeriodCloseJob save(AccountingPeriodCloseJob job);
}
