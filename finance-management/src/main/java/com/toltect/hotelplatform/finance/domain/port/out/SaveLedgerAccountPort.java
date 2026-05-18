package com.toltect.hotelplatform.finance.domain.port.out;

import com.toltect.hotelplatform.finance.domain.model.GeneralLedgerAccount;

public interface SaveLedgerAccountPort {
    GeneralLedgerAccount save(GeneralLedgerAccount account);
}
