package com.toltect.hotelplatform.distribution.domain.port.out;

import com.toltect.hotelplatform.distribution.domain.model.CommissionEntry;

public interface SaveCommissionEntryPort {
    CommissionEntry save(CommissionEntry entry);
}
