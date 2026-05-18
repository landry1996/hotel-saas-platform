package com.toltect.hotelplatform.intelligence.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Aggregated 360° guest profile — assembled on demand from all domain modules.
 * This is a pure read-model; it is not persisted.
 */
public record GuestProfile360Dto(
        UUID guestId,
        String fullName,
        String email,
        String preferenceLangue,
        String guestStatus,

        // Loyalty
        String memberNumber,
        String loyaltyTier,
        int pointsBalance,

        // Booking history
        int totalCompletedStays,
        BigDecimal totalSpent,
        String preferredCurrency,
        LocalDate lastStayDate,

        // Intelligence
        GuestSegmentDto currentSegment,
        NextStayPredictionDto nextStayPrediction,
        SentimentScoreDto sentiment,
        List<GuestRecommendationDto> activeRecommendations,

        Instant generatedAt
) {}
