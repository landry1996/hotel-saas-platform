package com.toltect.hotelplatform.intelligence.domain.model;

public enum RecommendationType {
    LOYALTY_ENROLL,          // New guest — invite to loyalty programme
    LOYALTY_TIER_UPGRADE,    // Close to next tier — nudge with points summary
    EXCLUSIVE_BENEFIT,       // PREMIUM + PLATINUM — exclusive perk notification
    UPSELL_SPA,              // Spa treatment offer
    UPSELL_DINING,           // Dining package offer
    UPSELL_LATE_CHECKOUT,    // Late check-out upsell
    COMEBACK_OFFER,          // Re-engagement for churned guests
    EARLY_BOOKING_DISCOUNT,  // Incentive for at-risk guests to rebook
    BIRTHDAY_OFFER,          // Special occasion marketing hook
    ANNIVERSARY_OFFER        // Nth stay anniversary recognition
}
