package com.toltect.hotelplatform.platform.core.application.dto;

import java.time.Instant;
import java.util.UUID;

public record TenantAdminSummaryDto(
        UUID id,
        String code,
        String publicName,
        String legalName,
        String status,
        String plan,
        int memberCount,
        String timezone,
        String locale,
        String currencyCode,
        Instant createdAt
) {}
