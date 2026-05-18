package com.toltect.hotelplatform.finance.domain.strategy;

import com.toltect.hotelplatform.identity.access.domain.model.ApprovalActionType;

public interface ApprovalRequirementStrategy {
    boolean requiresFourEyes(ApprovalActionType actionType);
}
