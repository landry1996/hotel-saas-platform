package com.toltect.hotelplatform.revenue.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record RevenueRecommendation(
        UUID id,
        UUID roomTypeId,
        LocalDate targetDate,
        BigDecimal baseRate,
        BigDecimal recommendedRate,
        BigDecimal yieldMultiplier,
        DemandLevel demandLevel,
        double predictedOccupancyRate,
        String rationale,
        RecommendationStatus status,
        OffsetDateTime generatedAt,
        OffsetDateTime createdAt
) {}
