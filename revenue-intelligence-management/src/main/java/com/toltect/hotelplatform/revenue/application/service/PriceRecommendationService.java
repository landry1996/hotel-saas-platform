package com.toltect.hotelplatform.revenue.application.service;

import com.toltect.hotelplatform.pricing.domain.port.in.PricingQueryUseCase;
import com.toltect.hotelplatform.revenue.application.command.RequestPriceRecommendationCommand;
import com.toltect.hotelplatform.revenue.application.dto.ForecastWindowDto;
import com.toltect.hotelplatform.revenue.application.dto.RevenueRecommendationDto;
import com.toltect.hotelplatform.revenue.application.engine.DemandForecastEngine;
import com.toltect.hotelplatform.revenue.application.engine.YieldCalculationEngine;
import com.toltect.hotelplatform.revenue.domain.model.DemandForecast;
import com.toltect.hotelplatform.revenue.domain.model.ForecastWindow;
import com.toltect.hotelplatform.revenue.domain.model.RecommendationStatus;
import com.toltect.hotelplatform.revenue.domain.model.RevenueRecommendation;
import com.toltect.hotelplatform.revenue.domain.port.in.RecommendRoomPriceUseCase;
import com.toltect.hotelplatform.revenue.domain.port.out.SaveRevenueRecommendationPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PriceRecommendationService implements RecommendRoomPriceUseCase {

    private final DemandForecastEngine forecastEngine;
    private final YieldCalculationEngine yieldEngine;
    private final PricingQueryUseCase pricingQueryUseCase;
    private final SaveRevenueRecommendationPort savePort;

    public PriceRecommendationService(DemandForecastEngine forecastEngine,
                                      YieldCalculationEngine yieldEngine,
                                      PricingQueryUseCase pricingQueryUseCase,
                                      SaveRevenueRecommendationPort savePort) {
        this.forecastEngine = forecastEngine;
        this.yieldEngine = yieldEngine;
        this.pricingQueryUseCase = pricingQueryUseCase;
        this.savePort = savePort;
    }

    @Override
    public RevenueRecommendationDto recommendPrice(RequestPriceRecommendationCommand command) {
        return compute(command.roomTypeId(), command.targetDate(), command.currency());
    }

    @Override
    public List<RevenueRecommendationDto> recommendPriceRange(UUID roomTypeId,
                                                               ForecastWindowDto window,
                                                               String currency) {
        ForecastWindow fw = ForecastWindow.of(window.from(), window.to());
        List<RevenueRecommendationDto> results = new ArrayList<>(fw.days());
        LocalDate current = window.from();
        while (!current.isAfter(window.to())) {
            results.add(compute(roomTypeId, current, currency));
            current = current.plusDays(1);
        }
        return results;
    }

    private RevenueRecommendationDto compute(UUID roomTypeId, LocalDate targetDate, String currency) {
        ForecastWindow window = ForecastWindow.nextDays(30);
        DemandForecast forecast = forecastEngine.compute(roomTypeId, targetDate, window);

        BigDecimal baseRate = pricingQueryUseCase
                .getEffectiveRate(roomTypeId, targetDate, currency)
                .rate().amount();

        YieldCalculationEngine.YieldResult yield = yieldEngine.calculate(
                baseRate, forecast.demandLevel(), forecast.predictedOccupancyRate(), targetDate);

        OffsetDateTime now = OffsetDateTime.now();
        RevenueRecommendation recommendation = new RevenueRecommendation(
                UUID.randomUUID(), roomTypeId, targetDate,
                baseRate, yield.recommendedRate(), yield.yieldMultiplier(),
                forecast.demandLevel(), forecast.predictedOccupancyRate(),
                yield.rationale(), RecommendationStatus.PENDING, now, now);

        RevenueRecommendation saved = savePort.save(recommendation);
        return toDto(saved);
    }

    private RevenueRecommendationDto toDto(RevenueRecommendation r) {
        return new RevenueRecommendationDto(
                r.id(), r.roomTypeId(), r.targetDate(),
                r.baseRate(), r.recommendedRate(), r.yieldMultiplier(),
                r.demandLevel(), r.predictedOccupancyRate(),
                r.rationale(), r.status(), r.generatedAt());
    }
}
