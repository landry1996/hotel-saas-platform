package com.toltect.hotelplatform.platform.core.application.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ProvisioningLogDto(
        UUID id,
        UUID tenantId,
        String tenantCode,
        String operationType,
        String status,
        OffsetDateTime executedAt,
        String detailsJson
) {}
