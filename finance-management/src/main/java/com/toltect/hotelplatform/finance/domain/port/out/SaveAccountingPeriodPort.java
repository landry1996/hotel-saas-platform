package com.toltect.hotelplatform.finance.domain.port.out;

import com.toltect.hotelplatform.finance.domain.model.AccountingPeriod;

public interface SaveAccountingPeriodPort {
    AccountingPeriod save(AccountingPeriod period);
}
