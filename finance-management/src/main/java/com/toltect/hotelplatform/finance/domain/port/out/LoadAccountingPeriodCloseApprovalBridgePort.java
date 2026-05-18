package com.toltect.hotelplatform.finance.domain.port.out;

import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodCloseApprovalBridge;

import java.util.Optional;
import java.util.UUID;

public interface LoadAccountingPeriodCloseApprovalBridgePort {
    Optional<AccountingPeriodCloseApprovalBridge> loadByCloseJobId(UUID closeJobId);
}
