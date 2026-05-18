package com.toltect.hotelplatform.platform.core.domain.event;

import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessScope;

import java.time.Instant;
import java.util.UUID;

public record SupportAccessRequestedEvent(
        UUID requestId,
        UUID requesterUserId,
        String requesterEmail,
        UUID tenantId,
        String tenantCode,
        SupportAccessScope scope,
        String justification,
        Instant occurredAt
) {}
