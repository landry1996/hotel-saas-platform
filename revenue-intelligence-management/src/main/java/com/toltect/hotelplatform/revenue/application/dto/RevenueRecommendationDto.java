package com.toltect.hotelplatform.revenue.application.dto;

import com.toltect.hotelplatform.revenue.domain.model.DemandLevel;
import com.toltect.hotelplatform.revenue.domain.model.RecommendationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record RevenueRecommendationDto(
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
        OffsetDateTime generatedAt
) {}
