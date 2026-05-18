package com.toltect.hotelplatform.intelligence.domain.model;

/**
 * RFM-derived guest segment. Order matters: higher ordinal = higher value guest.
 */
public enum SegmentType {
    NEW,          // No completed stays yet, or single recent first visit
    CHURNED,      // Long inactive, low overall engagement
    AT_RISK,      // Was active, engagement declining
    REGULAR,      // Steady, mid-value guest
    VIP_PROSPECT, // High engagement, approaching premium profile
    PREMIUM       // Top-tier: high recency + frequency + monetary value
}
