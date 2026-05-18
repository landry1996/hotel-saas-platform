package com.toltect.hotelplatform.intelligence.application.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record NextStayPredictionDto(
        UUID guestId,
        LocalDate predictedArrival,
        double confidenceScore,
        String modelVersion,
        String note,
        Instant computedAt
) {}
