package com.toltect.hotelplatform.finance.infrastructure.strategy;

import com.toltect.hotelplatform.finance.domain.strategy.ApprovalRequirementStrategy;
import com.toltect.hotelplatform.identity.access.domain.model.ApprovalActionType;
import org.springframework.stereotype.Component;

@Component
public class FinanceSensitiveApprovalRequirementStrategy implements ApprovalRequirementStrategy {
    @Override
    public boolean requiresFourEyes(ApprovalActionType actionType) {
        return actionType == ApprovalActionType.PERIOD_CLOSING || actionType == ApprovalActionType.REFUND_APPROVAL || actionType == ApprovalActionType.TENANT_CONFIGURATION_CHANGE;
    }
}
