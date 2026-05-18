package com.toltect.hotelplatform.finance.application.dto;

import com.toltect.hotelplatform.finance.domain.model.ApprovalRequestStatus;
import com.toltect.hotelplatform.identity.access.domain.model.ApprovalActionType;

import java.time.Instant;
import java.util.UUID;

public record ApprovalRequestDto(
        UUID id,
        UUID tenantId,
        ApprovalActionType actionType,
        String resourceType,
        String resourceId,
        UUID requestedBy,
        UUID approverId,
        ApprovalRequestStatus status,
        Instant requestedAt,
        Instant decidedAt,
        String decisionNote
) {}
