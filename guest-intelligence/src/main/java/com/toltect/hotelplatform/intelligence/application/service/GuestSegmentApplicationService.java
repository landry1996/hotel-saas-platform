package com.toltect.hotelplatform.intelligence.application.service;

import com.toltect.hotelplatform.booking.application.dto.ReservationDto;
import com.toltect.hotelplatform.booking.domain.model.ReservationStatus;
import com.toltect.hotelplatform.booking.domain.port.in.BookingQueryUseCase;
import com.toltect.hotelplatform.guest.domain.port.in.GuestLookupUseCase;
import com.toltect.hotelplatform.intelligence.application.dto.GuestRecommendationDto;
import com.toltect.hotelplatform.intelligence.application.dto.GuestSegmentDto;
import com.toltect.hotelplatform.intelligence.domain.event.GuestSegmentUpdatedEvent;
import com.toltect.hotelplatform.intelligence.domain.model.GuestRecommendation;
import com.toltect.hotelplatform.intelligence.domain.model.GuestSegment;
import com.toltect.hotelplatform.intelligence.domain.model.RecommendationStatus;
import com.toltect.hotelplatform.intelligence.domain.model.SegmentType;
import com.toltect.hotelplatform.intelligence.domain.port.in.BulkSegmentationUseCase;
import com.toltect.hotelplatform.intelligence.domain.port.in.GenerateRecommendationsUseCase;
import com.toltect.hotelplatform.intelligence.domain.port.in.GetGuestSegmentUseCase;
import com.toltect.hotelplatform.intelligence.domain.port.in.SegmentGuestUseCase;
import com.toltect.hotelplatform.intelligence.domain.port.out.LoadGuestRecommendationPort;
import com.toltect.hotelplatform.intelligence.domain.port.out.LoadGuestSegmentPort;
import com.toltect.hotelplatform.intelligence.domain.port.out.SaveGuestRecommendationPort;
import com.toltect.hotelplatform.intelligence.domain.port.out.SaveGuestSegmentPort;
import com.toltect.hotelplatform.intelligence.domain.service.GuestSegmentationEngine;
import com.toltect.hotelplatform.intelligence.domain.service.RecommendationEngine;
import com.toltect.hotelplatform.loyalty.domain.port.in.LoyaltyQueryUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class GuestSegmentApplicationService
        implements SegmentGuestUseCase, GetGuestSegmentUseCase,
                   BulkSegmentationUseCase, GenerateRecommendationsUseCase {

    private static final Logger log = LoggerFactory.getLogger(GuestSegmentApplicationService.class);

    private final GuestLookupUseCase guestLookupUseCase;
    private final BookingQueryUseCase bookingQueryUseCase;
    private final LoyaltyQueryUseCase loyaltyQueryUseCase;
    private final GuestSegmentationEngine segmentationEngine;
    private final RecommendationEngine recommendationEngine;
    private final LoadGuestSegmentPort loadGuestSegmentPort;
    private final SaveGuestSegmentPort saveGuestSegmentPort;
    private final LoadGuestRecommendationPort loadGuestRecommendationPort;
    private final SaveGuestRecommendationPort saveGuestRecommendationPort;
    private final ApplicationEventPublisher eventPublisher;

    public GuestSegmentApplicationService(GuestLookupUseCase guestLookupUseCase,
                                          BookingQueryUseCase bookingQueryUseCase,
                                          LoyaltyQueryUseCase loyaltyQueryUseCase,
                                          GuestSegmentationEngine segmentationEngine,
                                          RecommendationEngine recommendationEngine,
                                          LoadGuestSegmentPort loadGuestSegmentPort,
                                          SaveGuestSegmentPort saveGuestSegmentPort,
                                          LoadGuestRecommendationPort loadGuestRecommendationPort,
                                          SaveGuestRecommendationPort saveGuestRecommendationPort,
                                          ApplicationEventPublisher eventPublisher) {
        this.guestLookupUseCase = guestLookupUseCase;
        this.bookingQueryUseCase = bookingQueryUseCase;
        this.loyaltyQueryUseCase = loyaltyQueryUseCase;
        this.segmentationEngine = segmentationEngine;
        this.recommendationEngine = recommendationEngine;
        this.loadGuestSegmentPort = loadGuestSegmentPort;
        this.saveGuestSegmentPort = saveGuestSegmentPort;
        this.loadGuestRecommendationPort = loadGuestRecommendationPort;
        this.saveGuestRecommendationPort = saveGuestRecommendationPort;
        this.eventPublisher = eventPublisher;
    }

    // ── SegmentGuestUseCase ───────────────────────────────────────────────────

    @Override
    public GuestSegmentDto segment(UUID guestId) {
        List<ReservationDto> completedStays = completedStaysForGuest(guestId);

        long daysSinceLast = daysSinceLastStay(completedStays);
        int r = daysSinceLast < 0
                ? 0
                : segmentationEngine.scoreRecency(daysSinceLast);
        int f = segmentationEngine.scoreFrequency(completedStays.size());
        int m = segmentationEngine.scoreMonetary(totalSpent(completedStays));
        SegmentType newSegment = segmentationEngine.classify(r, f, m);

        Optional<GuestSegment> existing = loadGuestSegmentPort.loadByGuestId(guestId);
        GuestSegment segment = existing
                .map(gs -> gs.refresh(newSegment, r, f, m))
                .orElseGet(() -> GuestSegment.create(guestId, newSegment, r, f, m, "default"));

        GuestSegment saved = saveGuestSegmentPort.save(segment);

        SegmentType previous = existing.map(GuestSegment::segment).orElse(null);
        if (previous != newSegment) {
            eventPublisher.publishEvent(new GuestSegmentUpdatedEvent(
                    guestId, previous, newSegment, saved.rfmScore(),
                    saved.tenantCode(), java.time.Instant.now()));
        }

        return toDto(saved);
    }

    // ── GetGuestSegmentUseCase ────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Optional<GuestSegmentDto> findByGuestId(UUID guestId) {
        return loadGuestSegmentPort.loadByGuestId(guestId).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GuestSegmentDto> listBySegment(SegmentType segmentType) {
        return loadGuestSegmentPort.loadBySegment(segmentType).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<GuestSegmentDto> listAll() {
        return loadGuestSegmentPort.loadAll().stream().map(this::toDto).toList();
    }

    // ── BulkSegmentationUseCase ───────────────────────────────────────────────

    @Override
    public int segmentAll() {
        List<UUID> guestIds = guestLookupUseCase.findAll()
                .stream().map(g -> g.id()).toList();
        int count = 0;
        for (UUID guestId : guestIds) {
            try {
                segment(guestId);
                count++;
            } catch (Exception e) {
                log.warn("[INTELLIGENCE] Failed to segment guest {}: {}", guestId, e.getMessage());
            }
        }
        log.info("[INTELLIGENCE] Bulk segmentation complete — {} guests processed", count);
        return count;
    }

    // ── GenerateRecommendationsUseCase ────────────────────────────────────────

    @Override
    public List<GuestRecommendationDto> generate(UUID guestId) {
        GuestSegmentDto segmentDto = findByGuestId(guestId)
                .orElseGet(() -> segment(guestId));

        String loyaltyTier = loyaltyQueryUseCase.findByGuestId(guestId)
                .map(a -> a.tier().name())
                .orElse("NONE");
        boolean hasLoyalty = !"NONE".equals(loyaltyTier);

        int completedStays = (int) completedStaysForGuest(guestId).size();

        List<GuestRecommendation> recs = recommendationEngine.generate(
                guestId, segmentDto.segment(), loyaltyTier, completedStays, hasLoyalty);

        List<GuestRecommendation> saved = saveGuestRecommendationPort.saveAll(recs);
        return saved.stream().map(this::toDto).toList();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private List<ReservationDto> completedStaysForGuest(UUID guestId) {
        return bookingQueryUseCase.listReservations().stream()
                .filter(r -> guestId.equals(r.guestId()))
                .filter(r -> r.statut() == ReservationStatus.CHECKED_OUT)
                .toList();
    }

    private long daysSinceLastStay(List<ReservationDto> stays) {
        return stays.stream()
                .map(ReservationDto::dateDepartPrevue)
                .max(LocalDate::compareTo)
                .map(d -> ChronoUnit.DAYS.between(d, LocalDate.now()))
                .orElse(-1L);
    }

    private BigDecimal totalSpent(List<ReservationDto> stays) {
        return stays.stream()
                .map(r -> r.montantTotal() != null ? r.montantTotal() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private GuestSegmentDto toDto(GuestSegment s) {
        return new GuestSegmentDto(s.id(), s.guestId(), s.segment(),
                s.rfmScore(), s.recencyScore(), s.frequencyScore(), s.monetaryScore(),
                s.computedAt(), s.validUntil());
    }

    private GuestRecommendationDto toDto(GuestRecommendation r) {
        return new GuestRecommendationDto(r.id(), r.guestId(), r.type(),
                r.title(), r.body(), r.priority(), r.status(),
                r.createdAt(), r.expiresAt());
    }
}
