package com.toltect.hotelplatform.finance.domain.port.out;

import com.toltect.hotelplatform.finance.domain.model.AccountingPeriod;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadAccountingPeriodPort {
    Optional<AccountingPeriod> loadById(UUID id);
    List<AccountingPeriod> loadAll();
}
