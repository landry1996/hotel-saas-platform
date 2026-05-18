package com.toltect.hotelplatform.platform.core.application.dto;

import java.time.Instant;

public record SecurityOverviewDto(
        long auditEventsToday,
        long deniedEventsToday,
        long activeSupportAccesses,
        long pendingSupportRequests,
        long suspendedTenants,
        Instant computedAt
) {}
