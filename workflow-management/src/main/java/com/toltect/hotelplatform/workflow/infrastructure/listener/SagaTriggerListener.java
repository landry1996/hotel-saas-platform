package com.toltect.hotelplatform.workflow.infrastructure.listener;

import com.toltect.hotelplatform.booking.domain.event.GuestCheckedInEvent;
import com.toltect.hotelplatform.booking.domain.event.ReservationCancelledEvent;
import com.toltect.hotelplatform.booking.domain.port.in.BookingQueryUseCase;
import com.toltect.hotelplatform.workflow.application.command.StartBookingCancellationSagaCommand;
import com.toltect.hotelplatform.workflow.application.command.StartCheckInSagaCommand;
import com.toltect.hotelplatform.workflow.domain.port.in.StartBookingCancellationSagaUseCase;
import com.toltect.hotelplatform.workflow.domain.port.in.StartCheckInSagaUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Bridges domain events to saga starts — additive to existing listeners, never replaces them.
 * Runs @Async so the originating transaction commits before the saga begins.
 */
@Component
public class SagaTriggerListener {

    private static final Logger log = LoggerFactory.getLogger(SagaTriggerListener.class);

    private final StartCheckInSagaUseCase checkInSagaUseCase;
    private final StartBookingCancellationSagaUseCase cancellationSagaUseCase;
    private final BookingQueryUseCase bookingQueryUseCase;

    public SagaTriggerListener(StartCheckInSagaUseCase checkInSagaUseCase,
                               StartBookingCancellationSagaUseCase cancellationSagaUseCase,
                               BookingQueryUseCase bookingQueryUseCase) {
        this.checkInSagaUseCase = checkInSagaUseCase;
        this.cancellationSagaUseCase = cancellationSagaUseCase;
        this.bookingQueryUseCase = bookingQueryUseCase;
    }

    @Async
    @EventListener
    public void onGuestCheckedIn(GuestCheckedInEvent event) {
        bookingQueryUseCase.findReservationById(event.reservationId()).ifPresentOrElse(reservation -> {
            log.info("[SAGA-TRIGGER] Starting CheckInSaga for reservation {}", event.reservationId());
            checkInSagaUseCase.start(new StartCheckInSagaCommand(
                    event.reservationId(),
                    event.stayId(),
                    reservation.guestId(),
                    reservation.montantTotal() != null ? reservation.montantTotal().toPlainString() : "0.00",
                    reservation.devise() != null ? reservation.devise() : "EUR",
                    "default"
            ));
        }, () -> log.warn("[SAGA-TRIGGER] Reservation {} not found, CheckInSaga not started", event.reservationId()));
    }

    @Async
    @EventListener
    public void onReservationCancelled(ReservationCancelledEvent event) {
        log.info("[SAGA-TRIGGER] Starting BookingCancellationSaga for reservation {}", event.reservationId());
        cancellationSagaUseCase.start(new StartBookingCancellationSagaCommand(
                event.reservationId(),
                event.guestId(),
                "Reservation cancelled",
                0,
                "default"
        ));
    }
}
