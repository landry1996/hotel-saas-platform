package com.toltect.hotelplatform.intelligence.domain.service;

import com.toltect.hotelplatform.intelligence.domain.model.SentimentScore;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Placeholder sentiment analyser.
 * Returns NEUTRAL for all guests until an NLP engine is wired in.
 *
 * Integration points:
 *  - Guest feedback notes (DigitalCheckOut.feedbackNote from guest-journey-management)
 *  - In-room message content (GuestMessage from guest-journey-management)
 *  - External review platforms (TripAdvisor API, Google Reviews)
 *
 * Replace this class body with a REST call to an NLP microservice or
 * a local ONNX/HuggingFace model once the data pipeline is ready.
 */
@Component
public class SentimentAnalysisService {

    public SentimentScore analyze(UUID guestId) {
        return SentimentScore.neutral(guestId);
    }
}
