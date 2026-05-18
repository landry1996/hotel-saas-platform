package com.toltect.hotelplatform.intelligence.domain.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Placeholder for NLP-based sentiment analysis.
 * Currently returns NEUTRAL for all guests.
 * Wire to an NLP engine (AWS Comprehend, OpenAI, etc.) for real scores.
 */
public record SentimentScore(
        UUID guestId,
        SentimentLevel level,
        double score,
        String note,
        Instant analyzedAt
) {
    public static SentimentScore neutral(UUID guestId) {
        return new SentimentScore(guestId, SentimentLevel.NEUTRAL, 0.5,
                "NLP engine not yet connected. Returns neutral baseline.",
                Instant.now());
    }
}
