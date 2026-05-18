package com.toltect.hotelplatform.finance.domain.port.in;

import com.toltect.hotelplatform.finance.application.command.OpenAccountingPeriodCommand;
import com.toltect.hotelplatform.finance.domain.model.AccountingPeriod;

import java.util.List;

public interface ManageAccountingPeriodUseCase {
    AccountingPeriod openPeriod(OpenAccountingPeriodCommand command);
    List<AccountingPeriod> listPeriods();
}
