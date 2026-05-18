package com.toltect.hotelplatform.revenue.application.engine;

import com.toltect.hotelplatform.booking.application.dto.ReservationDto;
import com.toltect.hotelplatform.booking.domain.model.ReservationStatus;
import com.toltect.hotelplatform.booking.domain.port.in.BookingQueryUseCase;
import com.toltect.hotelplatform.revenue.domain.model.PriceElasticityProfile;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Price elasticity estimator.
 *
 * With insufficient data (< 10 completed bookings): returns the industry-standard
 * placeholder (coefficient = -1.5, confidence = 0.30).
 *
 * With sufficient data: derives a pickup-rate approximation from booking history.
 * This is NOT machine learning — it is a deterministic heuristic clearly labeled as such.
 * Replace with a proper regression model when historical data is sufficient.
 */
@Component
public class PriceElasticityEstimator {

    private static final int MIN_SAMPLE_SIZE = 10;
    private static final double INDUSTRY_STANDARD_ELASTICITY = -1.5;

    private final BookingQueryUseCase bookingQueryUseCase;

    public PriceElasticityEstimator(BookingQueryUseCase bookingQueryUseCase) {
        this.bookingQueryUseCase = bookingQueryUseCase;
    }

    public PriceElasticityProfile estimate(UUID roomTypeId) {
        List<ReservationDto> recentCompleted = bookingQueryUseCase.listReservations().stream()
                .filter(r -> Set.of(ReservationStatus.CHECKED_OUT, ReservationStatus.CONFIRMED)
                        .contains(r.statut()))
                .filter(r -> r.createdAt() != null
                        && r.createdAt().isAfter(OffsetDateTime.now().minusDays(90)))
                .toList();

        if (recentCompleted.size() < MIN_SAMPLE_SIZE) {
            return PriceElasticityProfile.industryStandard(roomTypeId);
        }

        // Pickup-rate heuristic: estimate sensitivity from average nightly revenue variance.
        // Bookings booked far in advance at lower rates (early-bird) vs last-minute at higher rates.
        // If the avg price paid is substantially below the expected rack rate, market is price-sensitive.
        double avgNightlyRevenue = recentCompleted.stream()
                .mapToDouble(r -> {
                    long nights = ChronoUnit.DAYS.between(r.dateArriveePrevue(), r.dateDepartPrevue());
                    return nights > 0 ? r.montantTotal().doubleValue() / nights : 0.0;
                })
                .average()
                .orElse(0.0);

        double stdDev = computeStdDev(recentCompleted, avgNightlyRevenue);

        // High price variance → higher elasticity (guests are shopping around)
        // Low variance → lower absolute elasticity (guests accept listed price)
        double coefficientOfVariation = avgNightlyRevenue > 0 ? stdDev / avgNightlyRevenue : 0;
        double estimatedElasticity = INDUSTRY_STANDARD_ELASTICITY * (1 + coefficientOfVariation);

        // Confidence scales with sample size, capped at 0.75 (no ground-truth ML fitting)
        double confidence = Math.min(0.75, 0.30 + (recentCompleted.size() - MIN_SAMPLE_SIZE) * 0.01);

        return new PriceElasticityProfile(
                roomTypeId,
                Math.max(-3.0, estimatedElasticity),
                confidence,
                "PICKUP_RATE_HEURISTIC",
                recentCompleted.size(),
                java.time.LocalDate.now(),
                OffsetDateTime.now());
    }

    private double computeStdDev(List<ReservationDto> reservations, double mean) {
        double sumSquaredDiff = reservations.stream()
                .mapToDouble(r -> {
                    long nights = ChronoUnit.DAYS.between(r.dateArriveePrevue(), r.dateDepartPrevue());
                    double nightly = nights > 0 ? r.montantTotal().doubleValue() / nights : mean;
                    return Math.pow(nightly - mean, 2);
                })
                .sum();
        return Math.sqrt(sumSquaredDiff / reservations.size());
    }
}
