package com.toltect.hotelplatform.intelligence.application.service;

import com.toltect.hotelplatform.booking.application.dto.ReservationDto;
import com.toltect.hotelplatform.booking.domain.model.ReservationStatus;
import com.toltect.hotelplatform.booking.domain.port.in.BookingQueryUseCase;
import com.toltect.hotelplatform.guest.application.dto.GuestDto;
import com.toltect.hotelplatform.guest.domain.port.in.GuestLookupUseCase;
import com.toltect.hotelplatform.intelligence.application.dto.*;
import com.toltect.hotelplatform.intelligence.domain.model.RecommendationStatus;
import com.toltect.hotelplatform.intelligence.domain.port.in.BuildGuestProfile360UseCase;
import com.toltect.hotelplatform.intelligence.domain.port.in.GetGuestSegmentUseCase;
import com.toltect.hotelplatform.intelligence.domain.port.in.SegmentGuestUseCase;
import com.toltect.hotelplatform.intelligence.domain.port.out.LoadGuestRecommendationPort;
import com.toltect.hotelplatform.intelligence.domain.service.NextStayPredictionService;
import com.toltect.hotelplatform.intelligence.domain.service.SentimentAnalysisService;
import com.toltect.hotelplatform.loyalty.domain.port.in.LoyaltyQueryUseCase;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class GuestProfileApplicationService implements BuildGuestProfile360UseCase {

    private final GuestLookupUseCase guestLookupUseCase;
    private final BookingQueryUseCase bookingQueryUseCase;
    private final LoyaltyQueryUseCase loyaltyQueryUseCase;
    private final SegmentGuestUseCase segmentGuestUseCase;
    private final GetGuestSegmentUseCase getGuestSegmentUseCase;
    private final LoadGuestRecommendationPort loadGuestRecommendationPort;
    private final NextStayPredictionService predictionService;
    private final SentimentAnalysisService sentimentService;

    public GuestProfileApplicationService(GuestLookupUseCase guestLookupUseCase,
                                          BookingQueryUseCase bookingQueryUseCase,
                                          LoyaltyQueryUseCase loyaltyQueryUseCase,
                                          SegmentGuestUseCase segmentGuestUseCase,
                                          GetGuestSegmentUseCase getGuestSegmentUseCase,
                                          LoadGuestRecommendationPort loadGuestRecommendationPort,
                                          NextStayPredictionService predictionService,
                                          SentimentAnalysisService sentimentService) {
        this.guestLookupUseCase = guestLookupUseCase;
        this.bookingQueryUseCase = bookingQueryUseCase;
        this.loyaltyQueryUseCase = loyaltyQueryUseCase;
        this.segmentGuestUseCase = segmentGuestUseCase;
        this.getGuestSegmentUseCase = getGuestSegmentUseCase;
        this.loadGuestRecommendationPort = loadGuestRecommendationPort;
        this.predictionService = predictionService;
        this.sentimentService = sentimentService;
    }

    @Override
    @Transactional
    public GuestProfile360Dto build(UUID guestId) {
        GuestDto guest = guestLookupUseCase.findById(guestId)
                .orElseThrow(() -> new NotFoundException("Guest not found: " + guestId));

        List<ReservationDto> completedStays = bookingQueryUseCase.listReservations().stream()
                .filter(r -> guestId.equals(r.guestId()))
                .filter(r -> r.statut() == ReservationStatus.CHECKED_OUT)
                .toList();

        BigDecimal totalSpent = completedStays.stream()
                .map(r -> r.montantTotal() != null ? r.montantTotal() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        LocalDate lastStayDate = completedStays.stream()
                .map(ReservationDto::dateDepartPrevue)
                .max(LocalDate::compareTo)
                .orElse(null);

        String preferredCurrency = completedStays.stream()
                .filter(r -> r.devise() != null)
                .map(ReservationDto::devise)
                .findFirst()
                .orElse("EUR");

        // Loyalty snapshot
        String memberNumber = null;
        String loyaltyTier = "NONE";
        int pointsBalance = 0;
        var loyaltyOpt = loyaltyQueryUseCase.findByGuestId(guestId);
        if (loyaltyOpt.isPresent()) {
            var loyalty = loyaltyOpt.get();
            memberNumber = loyalty.memberNumber();
            loyaltyTier = loyalty.tier().name();
            pointsBalance = loyalty.pointsBalance();
        }

        // Segment — compute fresh or reuse cached
        GuestSegmentDto segment = getGuestSegmentUseCase.findByGuestId(guestId)
                .filter(s -> !s.validUntil().isBefore(java.time.OffsetDateTime.now()))
                .orElseGet(() -> segmentGuestUseCase.segment(guestId));

        // Next-stay prediction
        List<LocalDate> stayDates = completedStays.stream()
                .map(ReservationDto::dateDepartPrevue)
                .toList();
        var prediction = predictionService.predict(guestId, stayDates);

        // Sentiment (placeholder)
        var sentiment = sentimentService.analyze(guestId);

        // Active recommendations
        List<GuestRecommendationDto> activeRecs = loadGuestRecommendationPort
                .loadByGuestIdAndStatus(guestId, RecommendationStatus.PENDING)
                .stream()
                .filter(r -> r.isActive())
                .map(r -> new GuestRecommendationDto(r.id(), r.guestId(), r.type(),
                        r.title(), r.body(), r.priority(), r.status(),
                        r.createdAt(), r.expiresAt()))
                .sorted((a, b) -> Integer.compare(b.priority(), a.priority()))
                .toList();

        return new GuestProfile360Dto(
                guestId,
                trim(guest.prenom()) + " " + trim(guest.nom()),
                guest.email(),
                guest.preferenceLangue(),
                guest.status() != null ? guest.status().name() : "ACTIVE",
                memberNumber,
                loyaltyTier,
                pointsBalance,
                completedStays.size(),
                totalSpent,
                preferredCurrency,
                lastStayDate,
                segment,
                new NextStayPredictionDto(prediction.guestId(), prediction.predictedArrival(),
                        prediction.confidenceScore(), prediction.modelVersion(),
                        prediction.note(), prediction.computedAt()),
                new SentimentScoreDto(sentiment.guestId(), sentiment.level(),
                        sentiment.score(), sentiment.note(), sentiment.analyzedAt()),
                activeRecs,
                Instant.now()
        );
    }

    private String trim(String s) {
        return s != null ? s.trim() : "";
    }
}
