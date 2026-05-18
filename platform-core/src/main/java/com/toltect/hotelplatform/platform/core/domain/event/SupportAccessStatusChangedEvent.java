package com.toltect.hotelplatform.platform.core.domain.event;

import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessStatus;

import java.time.Instant;
import java.util.UUID;

public record SupportAccessStatusChangedEvent(
        UUID requestId,
        UUID requesterUserId,
        String requesterEmail,
        UUID tenantId,
        String tenantCode,
        SupportAccessStatus newStatus,
        String reviewerNote,
        UUID actorUserId,
        Instant occurredAt
) {}
