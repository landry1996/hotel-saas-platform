package com.toltect.hotelplatform.finance.domain.port.out;

import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodCloseJob;

import java.util.Optional;
import java.util.UUID;

public interface LoadAccountingPeriodCloseJobPort {
    Optional<AccountingPeriodCloseJob> loadById(UUID id);
    Optional<AccountingPeriodCloseJob> loadByIdForUpdate(UUID id);
}
