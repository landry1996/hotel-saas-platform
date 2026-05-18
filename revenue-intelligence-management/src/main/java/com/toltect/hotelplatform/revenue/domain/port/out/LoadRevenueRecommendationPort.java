package com.toltect.hotelplatform.revenue.domain.port.out;

import com.toltect.hotelplatform.revenue.domain.model.RevenueRecommendation;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface LoadRevenueRecommendationPort {
    List<RevenueRecommendation> loadByRoomTypeAndDateRange(UUID roomTypeId, LocalDate from, LocalDate to);
}
