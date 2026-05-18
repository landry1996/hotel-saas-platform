package com.toltect.hotelplatform.billing.domain.port.out;

import com.toltect.hotelplatform.billing.domain.model.AccountingEntryLine;

import java.util.List;

public interface SaveAccountingEntryLinePort {
    void saveLines(List<AccountingEntryLine> lines);
}
