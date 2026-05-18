package com.toltect.hotelplatform.platform.core.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UsageMeter(
        UUID id,
        UUID tenantId,
        MeterKey meterKey,
        OffsetDateTime periodStart,
        OffsetDateTime periodEnd,
        long quantity,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
