package com.toltect.hotelplatform.platform.core.application.dto;

import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessScope;
import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessStatus;

import java.time.Instant;
import java.util.UUID;

public record SupportAccessRequestDto(
        UUID id,
        UUID requesterUserId,
        UUID tenantId,
        String tenantCode,
        SupportAccessScope scope,
        String justification,
        SupportAccessStatus status,
        boolean readOnly,
        boolean sensitiveDataAllowed,
        String reviewerNote,
        Instant expiresAt,
        Instant createdAt,
        Instant updatedAt
) {}
