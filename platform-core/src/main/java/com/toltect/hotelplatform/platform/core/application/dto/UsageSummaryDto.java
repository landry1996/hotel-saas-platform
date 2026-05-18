package com.toltect.hotelplatform.platform.core.application.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UsageSummaryDto(
        UUID tenantId,
        String meterKey,
        long quantity,
        long limit,
        double usagePercent,
        OffsetDateTime periodStart,
        OffsetDateTime periodEnd
) {}
