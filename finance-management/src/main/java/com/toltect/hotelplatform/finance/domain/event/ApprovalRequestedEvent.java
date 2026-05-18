package com.toltect.hotelplatform.finance.domain.event;

import com.toltect.hotelplatform.finance.domain.model.ApprovalRequestStatus;
import com.toltect.hotelplatform.identity.access.domain.model.ApprovalActionType;
import com.toltect.hotelplatform.shared.kernel.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record ApprovalRequestedEvent(
        UUID id,
        UUID tenantId,
        ApprovalActionType actionType,
        String resourceType,
        String resourceId,
        ApprovalRequestStatus status,
        UUID requestedBy,
        Instant occurredAt,
        String approverScope
) implements DomainEvent {}
