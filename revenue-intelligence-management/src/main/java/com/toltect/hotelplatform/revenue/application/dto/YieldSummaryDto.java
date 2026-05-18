package com.toltect.hotelplatform.revenue.application.dto;

import com.toltect.hotelplatform.revenue.domain.model.DemandLevel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record YieldSummaryDto(
        UUID roomTypeId,
        LocalDate date,
        DemandLevel demandLevel,
        double predictedOccupancyRate,
        BigDecimal baseRate,
        BigDecimal recommendedRate,
        BigDecimal yieldMultiplier,
        int confirmedBookings,
        int totalRooms,
        String currency
) {}
