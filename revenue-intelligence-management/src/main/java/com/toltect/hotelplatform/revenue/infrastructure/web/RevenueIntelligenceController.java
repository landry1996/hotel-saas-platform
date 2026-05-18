package com.toltect.hotelplatform.revenue.infrastructure.web;

import com.toltect.hotelplatform.revenue.application.command.GenerateForecastCommand;
import com.toltect.hotelplatform.revenue.application.command.RequestPriceRecommendationCommand;
import com.toltect.hotelplatform.revenue.application.dto.*;
import com.toltect.hotelplatform.revenue.domain.port.in.GenerateDemandForecastUseCase;
import com.toltect.hotelplatform.revenue.domain.port.in.RecommendRoomPriceUseCase;
import com.toltect.hotelplatform.revenue.domain.port.in.RevenueIntelligenceUseCase;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/revenue")
public class RevenueIntelligenceController {

    private final GenerateDemandForecastUseCase forecastUseCase;
    private final RecommendRoomPriceUseCase recommendUseCase;
    private final RevenueIntelligenceUseCase queryUseCase;

    public RevenueIntelligenceController(
            GenerateDemandForecastUseCase forecastUseCase,
            RecommendRoomPriceUseCase recommendUseCase,
            RevenueIntelligenceUseCase queryUseCase) {
        this.forecastUseCase = forecastUseCase;
        this.recommendUseCase = recommendUseCase;
        this.queryUseCase = queryUseCase;
    }

    @PostMapping("/forecasts")
    public ResponseEntity<List<DemandForecastDto>> generateForecast(
            @RequestBody GenerateForecastCommand command) {
        return ResponseEntity.ok(forecastUseCase.generateForecast(command));
    }

    @GetMapping("/forecasts/{roomTypeId}")
    public ResponseEntity<List<DemandForecastDto>> listForecasts(
            @PathVariable UUID roomTypeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(queryUseCase.listForecasts(roomTypeId, from, to));
    }

    @PostMapping("/recommendations")
    public ResponseEntity<RevenueRecommendationDto> recommendPrice(
            @RequestBody RequestPriceRecommendationCommand command) {
        return ResponseEntity.ok(recommendUseCase.recommendPrice(command));
    }

    @PostMapping("/recommendations/range")
    public ResponseEntity<List<RevenueRecommendationDto>> recommendPriceRange(
            @RequestParam UUID roomTypeId,
            @RequestBody ForecastWindowDto window,
            @RequestParam(defaultValue = "EUR") String currency) {
        return ResponseEntity.ok(recommendUseCase.recommendPriceRange(roomTypeId, window, currency));
    }

    @GetMapping("/recommendations/{roomTypeId}")
    public ResponseEntity<List<RevenueRecommendationDto>> listRecommendations(
            @PathVariable UUID roomTypeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(queryUseCase.listRecommendations(roomTypeId, from, to));
    }

    @GetMapping("/elasticity/{roomTypeId}")
    public ResponseEntity<PriceElasticityDto> estimateElasticity(@PathVariable UUID roomTypeId) {
        return ResponseEntity.ok(queryUseCase.estimateElasticity(roomTypeId));
    }

    @GetMapping("/yield-summary/{roomTypeId}")
    public ResponseEntity<YieldSummaryDto> getYieldSummary(
            @PathVariable UUID roomTypeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "EUR") String currency) {
        return ResponseEntity.ok(queryUseCase.getYieldSummary(roomTypeId, date, currency));
    }
}
