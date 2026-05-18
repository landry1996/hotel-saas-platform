package com.toltect.hotelplatform.revenue.domain.port.in;

import com.toltect.hotelplatform.revenue.application.dto.DemandForecastDto;
import com.toltect.hotelplatform.revenue.application.dto.PriceElasticityDto;
import com.toltect.hotelplatform.revenue.application.dto.RevenueRecommendationDto;
import com.toltect.hotelplatform.revenue.application.dto.YieldSummaryDto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface RevenueIntelligenceUseCase {
    List<DemandForecastDto> listForecasts(UUID roomTypeId, LocalDate from, LocalDate to);
    List<RevenueRecommendationDto> listRecommendations(UUID roomTypeId, LocalDate from, LocalDate to);
    PriceElasticityDto estimateElasticity(UUID roomTypeId);
    YieldSummaryDto getYieldSummary(UUID roomTypeId, LocalDate date, String currency);
}
