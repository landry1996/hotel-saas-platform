package com.toltect.hotelplatform.finance.application.command;

import com.toltect.hotelplatform.identity.access.domain.model.ApprovalActionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateApprovalRequestCommand(
        @NotNull UUID tenantId,
        @NotNull ApprovalActionType actionType,
        @NotBlank String resourceType,
        @NotBlank String resourceId,
        String payloadJson,
        @NotNull UUID requestedBy
) {}
