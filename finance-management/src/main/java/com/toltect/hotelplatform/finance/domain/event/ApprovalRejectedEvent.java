package com.toltect.hotelplatform.finance.domain.event;

import com.toltect.hotelplatform.finance.domain.model.ApprovalRequestStatus;
import com.toltect.hotelplatform.identity.access.domain.model.ApprovalActionType;
import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record ApprovalRejectedEvent(
        UUID approvalRequestId,
        UUID tenantId,
        ApprovalActionType actionType,
        String resourceType,
        String resourceId,
        ApprovalRequestStatus status,
        UUID rejectedBy,
        Instant occurredAt
) implements DomainEvent {}
