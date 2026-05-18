package com.toltect.hotelplatform.finance.domain.port.in;

import com.toltect.hotelplatform.finance.application.command.CreateLedgerAccountCommand;
import com.toltect.hotelplatform.finance.domain.model.GeneralLedgerAccount;

import java.util.List;

public interface ManageChartOfAccountsUseCase {
    GeneralLedgerAccount createAccount(CreateLedgerAccountCommand command);
    List<GeneralLedgerAccount> listAccounts();
}
