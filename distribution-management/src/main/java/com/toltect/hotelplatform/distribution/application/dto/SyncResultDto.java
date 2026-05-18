package com.toltect.hotelplatform.distribution.application.dto;

import com.toltect.hotelplatform.distribution.domain.model.SyncStatus;

import java.time.OffsetDateTime;
import java.util.List;

public record SyncResultDto(
        SyncStatus status,
        int itemsProcessed,
        int itemsFailed,
        List<String> errors,
        OffsetDateTime syncedAt
) {}
