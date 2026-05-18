package com.toltect.hotelplatform.intelligence.application.dto;

import com.toltect.hotelplatform.intelligence.domain.model.RecommendationStatus;
import com.toltect.hotelplatform.intelligence.domain.model.RecommendationType;

import java.time.OffsetDateTime;
import java.util.UUID;

public record GuestRecommendationDto(
        UUID id,
        UUID guestId,
        RecommendationType type,
        String title,
        String body,
        int priority,
        RecommendationStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime expiresAt
) {}
