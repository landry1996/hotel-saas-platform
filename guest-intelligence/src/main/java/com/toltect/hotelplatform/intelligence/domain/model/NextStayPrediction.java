package com.toltect.hotelplatform.intelligence.domain.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Placeholder for ML-based next-stay date prediction.
 * Currently uses average inter-stay interval heuristic.
 * Replace with a real ML call when an inference endpoint is available.
 */
public record NextStayPrediction(
        UUID guestId,
        LocalDate predictedArrival,
        double confidenceScore,
        String modelVersion,
        String note,
        Instant computedAt
) {
    public static NextStayPrediction unavailable(UUID guestId) {
        return new NextStayPrediction(guestId, null, 0.0,
                "heuristic-v0",
                "Insufficient stay history to predict next visit.",
                Instant.now());
    }

    public static NextStayPrediction heuristic(UUID guestId, LocalDate predictedDate, double confidence) {
        return new NextStayPrediction(guestId, predictedDate, confidence,
                "heuristic-v0",
                "Estimated from average inter-stay interval. Connect an ML model for higher accuracy.",
                Instant.now());
    }
}
