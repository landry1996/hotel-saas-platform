package com.toltect.hotelplatform.intelligence.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record GuestRecommendation(
        UUID id,
        UUID guestId,
        RecommendationType type,
        String title,
        String body,
        int priority,
        RecommendationStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime expiresAt
) {
    public static GuestRecommendation create(UUID guestId,
                                             RecommendationType type,
                                             String title,
                                             String body,
                                             int priority,
                                             int validDays) {
        OffsetDateTime now = OffsetDateTime.now();
        return new GuestRecommendation(
                UUID.randomUUID(), guestId, type, title, body,
                priority, RecommendationStatus.PENDING,
                now, now.plusDays(validDays));
    }

    public GuestRecommendation markSent() {
        return new GuestRecommendation(id, guestId, type, title, body,
                priority, RecommendationStatus.SENT, createdAt, expiresAt);
    }

    public boolean isActive() {
        return status == RecommendationStatus.PENDING
                && (expiresAt == null || OffsetDateTime.now().isBefore(expiresAt));
    }
}
