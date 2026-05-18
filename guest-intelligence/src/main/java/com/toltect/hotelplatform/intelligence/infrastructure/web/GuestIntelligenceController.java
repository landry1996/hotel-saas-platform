package com.toltect.hotelplatform.intelligence.infrastructure.web;

import com.toltect.hotelplatform.intelligence.application.dto.*;
import com.toltect.hotelplatform.intelligence.domain.model.SegmentType;
import com.toltect.hotelplatform.intelligence.domain.port.in.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/intelligence")
public class GuestIntelligenceController {

    private final BuildGuestProfile360UseCase profileUseCase;
    private final SegmentGuestUseCase segmentUseCase;
    private final GetGuestSegmentUseCase getSegmentUseCase;
    private final GenerateRecommendationsUseCase recommendationsUseCase;
    private final BulkSegmentationUseCase bulkSegmentationUseCase;

    public GuestIntelligenceController(BuildGuestProfile360UseCase profileUseCase,
                                       SegmentGuestUseCase segmentUseCase,
                                       GetGuestSegmentUseCase getSegmentUseCase,
                                       GenerateRecommendationsUseCase recommendationsUseCase,
                                       BulkSegmentationUseCase bulkSegmentationUseCase) {
        this.profileUseCase = profileUseCase;
        this.segmentUseCase = segmentUseCase;
        this.getSegmentUseCase = getSegmentUseCase;
        this.recommendationsUseCase = recommendationsUseCase;
        this.bulkSegmentationUseCase = bulkSegmentationUseCase;
    }

    // ── Guest 360 Profile ──────────────────────────────────────────────────────

    @GetMapping("/guests/{guestId}/profile")
    public GuestProfile360Dto getProfile(@PathVariable UUID guestId) {
        return profileUseCase.build(guestId);
    }

    // ── Segmentation ───────────────────────────────────────────────────────────

    @PostMapping("/guests/{guestId}/segment")
    public GuestSegmentDto segmentGuest(@PathVariable UUID guestId) {
        return segmentUseCase.segment(guestId);
    }

    @GetMapping("/guests/{guestId}/segment")
    public GuestSegmentDto getSegment(@PathVariable UUID guestId) {
        return getSegmentUseCase.findByGuestId(guestId)
                .orElseGet(() -> segmentUseCase.segment(guestId));
    }

    @GetMapping("/segments")
    public List<GuestSegmentDto> listAllSegments() {
        return getSegmentUseCase.listAll();
    }

    @GetMapping("/segments/{segmentType}")
    public List<GuestSegmentDto> listBySegment(@PathVariable SegmentType segmentType) {
        return getSegmentUseCase.listBySegment(segmentType);
    }

    // ── Recommendations ────────────────────────────────────────────────────────

    @PostMapping("/guests/{guestId}/recommendations")
    @ResponseStatus(HttpStatus.CREATED)
    public List<GuestRecommendationDto> generateRecommendations(@PathVariable UUID guestId) {
        return recommendationsUseCase.generate(guestId);
    }

    // ── Bulk Operations ────────────────────────────────────────────────────────

    @PostMapping("/bulk/segment-all")
    public BulkSegmentationResultDto segmentAll() {
        int count = bulkSegmentationUseCase.segmentAll();
        return new BulkSegmentationResultDto(count, "Segmentation complete");
    }

    public record BulkSegmentationResultDto(int guestsProcessed, String message) {}
}
