package com.toltect.hotelplatform.finance.domain.port.out;

import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodCloseApprovalBridge;

public interface SaveAccountingPeriodCloseApprovalBridgePort {
    AccountingPeriodCloseApprovalBridge save(AccountingPeriodCloseApprovalBridge bridge);
}
