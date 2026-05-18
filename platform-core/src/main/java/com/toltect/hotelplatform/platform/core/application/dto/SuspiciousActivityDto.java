package com.toltect.hotelplatform.platform.core.application.dto;

import java.time.Instant;
import java.util.UUID;

public record SuspiciousActivityDto(
        UUID id,
        String eventType,
        String description,
        String actorEmail,
        UUID targetTenantId,
        String ipAddress,
        Instant detectedAt,
        String severity        // LOW | MEDIUM | HIGH | CRITICAL
) {}
