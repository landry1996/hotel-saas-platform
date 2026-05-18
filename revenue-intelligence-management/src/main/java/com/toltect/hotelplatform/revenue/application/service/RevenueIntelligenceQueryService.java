package com.toltect.hotelplatform.revenue.application.service;

import com.toltect.hotelplatform.pricing.domain.port.in.PricingQueryUseCase;
import com.toltect.hotelplatform.revenue.application.dto.DemandForecastDto;
import com.toltect.hotelplatform.revenue.application.dto.ForecastWindowDto;
import com.toltect.hotelplatform.revenue.application.dto.PriceElasticityDto;
import com.toltect.hotelplatform.revenue.application.dto.RevenueRecommendationDto;
import com.toltect.hotelplatform.revenue.application.dto.YieldSummaryDto;
import com.toltect.hotelplatform.revenue.application.engine.DemandForecastEngine;
import com.toltect.hotelplatform.revenue.application.engine.PriceElasticityEstimator;
import com.toltect.hotelplatform.revenue.application.engine.YieldCalculationEngine;
import com.toltect.hotelplatform.revenue.domain.model.DemandForecast;
import com.toltect.hotelplatform.revenue.domain.model.ForecastWindow;
import com.toltect.hotelplatform.revenue.domain.model.PriceElasticityProfile;
import com.toltect.hotelplatform.revenue.domain.model.RevenueRecommendation;
import com.toltect.hotelplatform.revenue.domain.port.in.RevenueIntelligenceUseCase;
import com.toltect.hotelplatform.revenue.domain.port.out.LoadDemandForecastPort;
import com.toltect.hotelplatform.revenue.domain.port.out.LoadRevenueRecommendationPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class RevenueIntelligenceQueryService implements RevenueIntelligenceUseCase {

    private final LoadDemandForecastPort loadForecastPort;
    private final LoadRevenueRecommendationPort loadRecommendationPort;
    private final DemandForecastEngine forecastEngine;
    private final YieldCalculationEngine yieldEngine;
    private final PriceElasticityEstimator elasticityEstimator;
    private final PricingQueryUseCase pricingQueryUseCase;

    public RevenueIntelligenceQueryService(LoadDemandForecastPort loadForecastPort,
                                           LoadRevenueRecommendationPort loadRecommendationPort,
                                           DemandForecastEngine forecastEngine,
                                           YieldCalculationEngine yieldEngine,
                                           PriceElasticityEstimator elasticityEstimator,
                                           PricingQueryUseCase pricingQueryUseCase) {
        this.loadForecastPort = loadForecastPort;
        this.loadRecommendationPort = loadRecommendationPort;
        this.forecastEngine = forecastEngine;
        this.yieldEngine = yieldEngine;
        this.elasticityEstimator = elasticityEstimator;
        this.pricingQueryUseCase = pricingQueryUseCase;
    }

    @Override
    public List<DemandForecastDto> listForecasts(UUID roomTypeId, LocalDate from, LocalDate to) {
        return loadForecastPort.loadByRoomTypeAndDateRange(roomTypeId, from, to)
                .stream().map(this::toForecastDto).toList();
    }

    @Override
    public List<RevenueRecommendationDto> listRecommendations(UUID roomTypeId, LocalDate from, LocalDate to) {
        return loadRecommendationPort.loadByRoomTypeAndDateRange(roomTypeId, from, to)
                .stream().map(this::toRecommendationDto).toList();
    }

    @Override
    public PriceElasticityDto estimateElasticity(UUID roomTypeId) {
        PriceElasticityProfile profile = elasticityEstimator.estimate(roomTypeId);
        return new PriceElasticityDto(
                profile.roomTypeId(), profile.elasticityCoefficient(),
                profile.confidenceScore(), profile.methodology(),
                profile.sampleSize(), profile.estimatedFor(), profile.computedAt());
    }

    @Override
    public YieldSummaryDto getYieldSummary(UUID roomTypeId, LocalDate date, String currency) {
        ForecastWindow window = ForecastWindow.nextDays(30);
        DemandForecast forecast = forecastEngine.compute(roomTypeId, date, window);

        BigDecimal baseRate = pricingQueryUseCase
                .getEffectiveRate(roomTypeId, date, currency)
                .rate().amount();

        YieldCalculationEngine.YieldResult yield = yieldEngine.calculate(
                baseRate, forecast.demandLevel(), forecast.predictedOccupancyRate(), date);

        return new YieldSummaryDto(
                roomTypeId, date, forecast.demandLevel(),
                forecast.predictedOccupancyRate(),
                baseRate, yield.recommendedRate(), yield.yieldMultiplier(),
                forecast.confirmedBookings(), forecast.totalRooms(), currency);
    }

    private DemandForecastDto toForecastDto(DemandForecast f) {
        return new DemandForecastDto(
                f.id(), f.roomTypeId(), f.forecastDate(),
                new ForecastWindowDto(f.window().from(), f.window().to()),
                f.predictedOccupancyRate(), f.demandLevel(),
                f.confirmedBookings(), f.totalRooms(),
                f.leadTimeFactor(), f.generatedAt());
    }

    private RevenueRecommendationDto toRecommendationDto(RevenueRecommendation r) {
        return new RevenueRecommendationDto(
                r.id(), r.roomTypeId(), r.targetDate(),
                r.baseRate(), r.recommendedRate(), r.yieldMultiplier(),
                r.demandLevel(), r.predictedOccupancyRate(),
                r.rationale(), r.status(), r.generatedAt());
    }
}
