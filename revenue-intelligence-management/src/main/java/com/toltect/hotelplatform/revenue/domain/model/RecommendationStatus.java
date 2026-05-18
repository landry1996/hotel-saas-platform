package com.toltect.hotelplatform.revenue.domain.model;

public enum RecommendationStatus {
    PENDING,   // generated, not yet acted upon
    APPLIED,   // pricing updated accordingly
    REJECTED,  // revenue manager declined
    EXPIRED    // target date has passed
}
