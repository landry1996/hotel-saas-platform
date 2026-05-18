package com.toltect.hotelplatform.revenue.domain.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record DemandForecast(
        UUID id,
        UUID roomTypeId,
        LocalDate forecastDate,
        ForecastWindow window,
        double predictedOccupancyRate,
        DemandLevel demandLevel,
        int confirmedBookings,
        int totalRooms,
        double leadTimeFactor,
        OffsetDateTime generatedAt,
        OffsetDateTime createdAt
) {}
