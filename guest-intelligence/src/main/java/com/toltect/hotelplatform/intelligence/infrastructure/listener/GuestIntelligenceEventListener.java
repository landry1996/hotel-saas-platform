package com.toltect.hotelplatform.intelligence.infrastructure.listener;

import com.toltect.hotelplatform.booking.domain.event.GuestCheckedInEvent;
import com.toltect.hotelplatform.booking.domain.event.ReservationCancelledEvent;
import com.toltect.hotelplatform.booking.domain.port.in.BookingQueryUseCase;
import com.toltect.hotelplatform.intelligence.domain.event.GuestSegmentUpdatedEvent;
import com.toltect.hotelplatform.intelligence.domain.model.SegmentType;
import com.toltect.hotelplatform.intelligence.domain.port.in.GenerateRecommendationsUseCase;
import com.toltect.hotelplatform.intelligence.domain.port.in.SegmentGuestUseCase;
import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.model.NotificationOutboxMessage;
import com.toltect.hotelplatform.notification.domain.model.NotificationOutboxStatus;
import com.toltect.hotelplatform.notification.domain.port.out.SaveNotificationOutboxPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Additive listener — never replaces existing booking/journey listeners.
 * Triggers intelligence updates after significant guest lifecycle events.
 */
@Component
public class GuestIntelligenceEventListener {

    private static final Logger log = LoggerFactory.getLogger(GuestIntelligenceEventListener.class);

    private final BookingQueryUseCase bookingQueryUseCase;
    private final SegmentGuestUseCase segmentGuestUseCase;
    private final GenerateRecommendationsUseCase generateRecommendationsUseCase;
    private final SaveNotificationOutboxPort saveNotificationOutboxPort;

    public GuestIntelligenceEventListener(BookingQueryUseCase bookingQueryUseCase,
                                          SegmentGuestUseCase segmentGuestUseCase,
                                          GenerateRecommendationsUseCase generateRecommendationsUseCase,
                                          SaveNotificationOutboxPort saveNotificationOutboxPort) {
        this.bookingQueryUseCase = bookingQueryUseCase;
        this.segmentGuestUseCase = segmentGuestUseCase;
        this.generateRecommendationsUseCase = generateRecommendationsUseCase;
        this.saveNotificationOutboxPort = saveNotificationOutboxPort;
    }

    @Async
    @EventListener
    public void onGuestCheckedIn(GuestCheckedInEvent event) {
        bookingQueryUseCase.findReservationById(event.reservationId()).ifPresent(reservation -> {
            UUID guestId = reservation.guestId();
            log.debug("[INTELLIGENCE] Check-in detected for guest {} — refreshing segment", guestId);
            try {
                segmentGuestUseCase.segment(guestId);
                generateRecommendationsUseCase.generate(guestId);
            } catch (Exception e) {
                log.warn("[INTELLIGENCE] Segment refresh failed for guest {}: {}", guestId, e.getMessage());
            }
        });
    }

    @Async
    @EventListener
    public void onReservationCancelled(ReservationCancelledEvent event) {
        log.debug("[INTELLIGENCE] Cancellation detected for reservation {} — refreshing segment",
                event.reservationId());
        try {
            // Cancellation may push a guest toward AT_RISK — re-segment immediately
            segmentGuestUseCase.segment(event.guestId());
        } catch (Exception e) {
            log.warn("[INTELLIGENCE] Segment refresh failed after cancellation for guest {}: {}",
                    event.guestId(), e.getMessage());
        }
    }

    /**
     * Sends a marketing notification when a guest moves to a higher-value segment.
     * Triggered by GuestSegmentApplicationService via ApplicationEventPublisher.
     */
    @Async
    @EventListener
    public void onSegmentUpgraded(GuestSegmentUpdatedEvent event) {
        if (!isUpgrade(event.previousSegment(), event.newSegment())) return;

        log.info("[INTELLIGENCE] Guest {} upgraded from {} to {} — sending segment notification",
                event.guestId(), event.previousSegment(), event.newSegment());

        String subject = buildUpgradeSubject(event.newSegment());
        String content = buildUpgradeContent(event.newSegment(), event.rfmScore());
        OffsetDateTime now = OffsetDateTime.now();

        saveNotificationOutboxPort.save(new NotificationOutboxMessage(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "GUEST_SEGMENT_UPGRADED",
                NotificationChannel.EMAIL,
                event.guestId().toString(),
                subject,
                content,
                event.tenantCode(),
                0, now,
                NotificationOutboxStatus.PENDING,
                null, now, now
        ));
    }

    private boolean isUpgrade(SegmentType previous, SegmentType next) {
        if (previous == null) return false;
        return next.ordinal() > previous.ordinal();
    }

    private String buildUpgradeSubject(SegmentType segment) {
        return switch (segment) {
            case VIP_PROSPECT -> "You've reached VIP Prospect status!";
            case PREMIUM -> "Welcome to our Premium Guest programme";
            default -> "Your guest profile has been updated";
        };
    }

    private String buildUpgradeContent(SegmentType segment, int rfmScore) {
        return "Congratulations! Based on your loyalty and stays, you have been elevated to "
                + segment.name() + " status (RFM score: " + rfmScore + "). "
                + "New exclusive benefits are now available in your profile.";
    }
}
