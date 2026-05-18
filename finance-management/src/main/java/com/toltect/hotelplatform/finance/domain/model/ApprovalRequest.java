package com.toltect.hotelplatform.finance.domain.model;

import com.toltect.hotelplatform.identity.access.domain.model.ApprovalActionType;

import java.time.Instant;
import java.util.UUID;

public record ApprovalRequest(
        UUID id,
        UUID tenantId,
        ApprovalActionType actionType,
        String resourceType,
        String resourceId,
        String payloadJson,
        UUID requestedBy,
        UUID approverId,
        ApprovalRequestStatus status,
        Instant requestedAt,
        Instant decidedAt,
        String decisionNote
) {}
