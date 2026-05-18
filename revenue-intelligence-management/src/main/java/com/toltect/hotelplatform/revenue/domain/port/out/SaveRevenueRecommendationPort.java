package com.toltect.hotelplatform.revenue.domain.port.out;

import com.toltect.hotelplatform.revenue.domain.model.RevenueRecommendation;

public interface SaveRevenueRecommendationPort {
    RevenueRecommendation save(RevenueRecommendation recommendation);
}
