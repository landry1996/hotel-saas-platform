package com.toltect.hotelplatform.revenue.application.engine;

import com.toltect.hotelplatform.revenue.domain.model.DemandLevel;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Rule-based yield calculation engine.
 * Applies demand-tier multipliers and lead-time adjustments to base rate.
 * All thresholds and multipliers are explicit and auditable — no hidden logic.
 */
@Component
public class YieldCalculationEngine {

    public record YieldResult(
            BigDecimal recommendedRate,
            BigDecimal yieldMultiplier,
            String rationale
    ) {}

    public YieldResult calculate(BigDecimal baseRate, DemandLevel demandLevel,
                                 double occupancyRate, LocalDate targetDate) {
        BigDecimal demandMultiplier = switch (demandLevel) {
            case LOW    -> new BigDecimal("0.80");
            case MEDIUM -> new BigDecimal("1.00");
            case HIGH   -> new BigDecimal("1.20");
            case PEAK   -> new BigDecimal("1.50");
        };

        long daysAhead = ChronoUnit.DAYS.between(LocalDate.now(), targetDate);
        BigDecimal leadTimeAdj = computeLeadTimeAdjustment(daysAhead);

        BigDecimal finalMultiplier = demandMultiplier.multiply(leadTimeAdj)
                .setScale(4, RoundingMode.HALF_UP);
        BigDecimal recommendedRate = baseRate.multiply(finalMultiplier)
                .setScale(2, RoundingMode.HALF_UP);

        String rationale = buildRationale(demandLevel, occupancyRate, daysAhead,
                demandMultiplier, leadTimeAdj, finalMultiplier);

        return new YieldResult(recommendedRate, finalMultiplier, rationale);
    }

    private BigDecimal computeLeadTimeAdjustment(long daysAhead) {
        if (daysAhead > 90) return new BigDecimal("0.95"); // early-bird incentive
        if (daysAhead > 30) return new BigDecimal("0.98");
        if (daysAhead < 3)  return new BigDecimal("1.15"); // last-minute premium
        if (daysAhead < 7)  return new BigDecimal("1.10");
        return BigDecimal.ONE;
    }

    private String buildRationale(DemandLevel demand, double occupancy, long daysAhead,
                                  BigDecimal demandMult, BigDecimal leadAdj, BigDecimal finalMult) {
        String leadLabel = daysAhead > 90 ? "early-bird (-5%)"
                : daysAhead > 30 ? "advance (-2%)"
                : daysAhead < 3 ? "last-minute (+15%)"
                : daysAhead < 7 ? "short lead (+10%)"
                : "standard";

        return "Demand: %s (%.0f%% occupancy, T+%d days). Demand ×%.2f, Lead-time %s ×%.2f → Final ×%.4f"
                .formatted(demand, occupancy * 100, daysAhead,
                        demandMult.doubleValue(), leadLabel, leadAdj.doubleValue(), finalMult.doubleValue());
    }
}
