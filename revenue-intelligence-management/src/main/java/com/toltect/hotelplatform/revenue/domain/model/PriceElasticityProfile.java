package com.toltect.hotelplatform.revenue.domain.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PriceElasticityProfile(
        UUID roomTypeId,
        double elasticityCoefficient,
        double confidenceScore,
        String methodology,
        int sampleSize,
        LocalDate estimatedFor,
        OffsetDateTime computedAt
) {
    /** Industry-standard placeholder: 1% price increase → 1.5% demand decrease. */
    public static PriceElasticityProfile industryStandard(UUID roomTypeId) {
        return new PriceElasticityProfile(
                roomTypeId, -1.5, 0.30,
                "INDUSTRY_STANDARD_PLACEHOLDER", 0,
                LocalDate.now(), OffsetDateTime.now());
    }
}
