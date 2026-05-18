package com.toltect.hotelplatform.intelligence.application.dto;

import com.toltect.hotelplatform.intelligence.domain.model.SentimentLevel;

import java.time.Instant;
import java.util.UUID;

public record SentimentScoreDto(
        UUID guestId,
        SentimentLevel level,
        double score,
        String note,
        Instant analyzedAt
) {}
