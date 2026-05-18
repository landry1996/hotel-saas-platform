package com.toltect.hotelplatform.revenue.application.dto;

import com.toltect.hotelplatform.revenue.domain.model.DemandLevel;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record DemandForecastDto(
        UUID id,
        UUID roomTypeId,
        LocalDate forecastDate,
        ForecastWindowDto window,
        double predictedOccupancyRate,
        DemandLevel demandLevel,
        int confirmedBookings,
        int totalRooms,
        double leadTimeFactor,
        OffsetDateTime generatedAt
) {}
