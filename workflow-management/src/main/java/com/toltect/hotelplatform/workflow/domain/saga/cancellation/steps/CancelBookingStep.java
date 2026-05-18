package com.toltect.hotelplatform.workflow.domain.saga.cancellation.steps;

import com.toltect.hotelplatform.booking.domain.port.in.CancelReservationUseCase;
import com.toltect.hotelplatform.workflow.domain.event.SagaCompensationRequiredEvent;
import com.toltect.hotelplatform.workflow.domain.model.SagaType;
import com.toltect.hotelplatform.workflow.domain.saga.SagaStep;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
public class CancelBookingStep implements SagaStep {

    private final CancelReservationUseCase cancelReservationUseCase;
    private final ApplicationEventPublisher eventPublisher;

    public CancelBookingStep(CancelReservationUseCase cancelReservationUseCase,
                             ApplicationEventPublisher eventPublisher) {
        this.cancelReservationUseCase = cancelReservationUseCase;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public String name() { return "CANCEL_BOOKING"; }

    @Override
    public void execute(Map<String, String> context) {
        UUID reservationId = UUID.fromString(context.get("reservationId"));
        var reservation = cancelReservationUseCase.cancelReservation(reservationId);
        context.put("bookingCancelledStatus", reservation.statut().name());
    }

    @Override
    public void compensate(Map<String, String> context) {
        // Cancellation cannot be undone automatically — the reservation is already cancelled
        // in the booking domain. Ops must manually re-book if needed.
        eventPublisher.publishEvent(new SagaCompensationRequiredEvent(
                UUID.fromString(context.getOrDefault("sagaId", UUID.randomUUID().toString())),
                SagaType.BOOKING_CANCELLATION,
                UUID.fromString(context.get("reservationId")),
                name(),
                "Booking cancellation cannot be automatically reversed. "
                        + "Manual re-booking required for reservation " + context.get("reservationId"),
                Map.copyOf(context),
                Instant.now()
        ));
    }
}
