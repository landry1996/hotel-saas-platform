package com.toltect.hotelplatform.intelligence.domain.service;

import com.toltect.hotelplatform.intelligence.domain.model.NextStayPrediction;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

/**
 * Heuristic placeholder for next-stay prediction.
 * Uses average inter-stay interval from completed stays history (as epoch-day longs).
 *
 * Replace with an ML inference call (e.g. SageMaker, Vertex AI, or a local ONNX model)
 * once historical data volume justifies it.
 */
@Component
public class NextStayPredictionService {

    public NextStayPrediction predict(UUID guestId, List<LocalDate> completedStayDates) {
        if (completedStayDates.size() < 2) {
            return NextStayPrediction.unavailable(guestId);
        }

        List<LocalDate> sorted = completedStayDates.stream().sorted().toList();
        long totalGap = 0;
        for (int i = 1; i < sorted.size(); i++) {
            totalGap += ChronoUnit.DAYS.between(sorted.get(i - 1), sorted.get(i));
        }
        long avgGap = totalGap / (sorted.size() - 1);

        LocalDate lastStay = sorted.get(sorted.size() - 1);
        LocalDate predicted = lastStay.plusDays(avgGap);

        // Simple confidence: more data points and shorter gap → higher confidence
        double confidence = Math.min(0.9, 0.3 + (sorted.size() * 0.06));

        return NextStayPrediction.heuristic(guestId, predicted, confidence);
    }
}
