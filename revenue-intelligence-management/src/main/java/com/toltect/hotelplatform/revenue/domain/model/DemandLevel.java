package com.toltect.hotelplatform.revenue.domain.model;

public enum DemandLevel {
    LOW,     // < 40% occupancy
    MEDIUM,  // 40–70%
    HIGH,    // 70–85%
    PEAK;    // > 85%

    public static DemandLevel from(double occupancyRate) {
        if (occupancyRate >= 0.85) return PEAK;
        if (occupancyRate >= 0.70) return HIGH;
        if (occupancyRate >= 0.40) return MEDIUM;
        return LOW;
    }
}
