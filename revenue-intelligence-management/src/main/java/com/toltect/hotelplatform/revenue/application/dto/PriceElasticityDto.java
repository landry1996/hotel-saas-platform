package com.toltect.hotelplatform.revenue.application.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PriceElasticityDto(
        UUID roomTypeId,
        double elasticityCoefficient,
        double confidenceScore,
        String methodology,
        int sampleSize,
        LocalDate estimatedFor,
        OffsetDateTime computedAt
) {}
