package com.toltect.hotelplatform.finance.domain.port.out;

import com.toltect.hotelplatform.finance.domain.model.GeneralLedgerAccount;

import java.util.List;

public interface LoadLedgerAccountPort {
    List<GeneralLedgerAccount> loadAll();
}
