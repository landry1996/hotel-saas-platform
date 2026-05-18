package com.toltect.hotelplatform.intelligence.domain.model;

public enum RecommendationStatus {
    PENDING,   // Not yet delivered
    SENT,      // Pushed to notification outbox
    ACCEPTED,  // Guest acted on the offer
    DISMISSED, // Guest declined or expired
    EXPIRED    // Past expiry without response
}
