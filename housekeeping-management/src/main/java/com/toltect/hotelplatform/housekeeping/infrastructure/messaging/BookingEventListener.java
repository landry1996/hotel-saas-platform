package com.toltect.hotelplatform.housekeeping.infrastructure.messaging;

import com.toltect.hotelplatform.booking.domain.event.GuestCheckedOutEvent;
import com.toltect.hotelplatform.booking.domain.port.in.BookingQueryUseCase;
import com.toltect.hotelplatform.housekeeping.application.command.CreateHousekeepingTaskCommand;
import com.toltect.hotelplatform.housekeeping.domain.model.TaskPriority;
import com.toltect.hotelplatform.housekeeping.domain.model.TaskType;
import com.toltect.hotelplatform.housekeeping.domain.port.in.CreateHousekeepingTaskUseCase;
import com.toltect.hotelplatform.housekeeping.domain.port.in.RoomReadinessUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Bridges booking domain events to housekeeping workflows.
 * Checkout → TURNOVER task + DIRTY readiness.
 */
@Component("housekeepingBookingEventListener")
public class BookingEventListener {

    private static final Logger log = LoggerFactory.getLogger(BookingEventListener.class);

    private final BookingQueryUseCase bookingQuery;
    private final CreateHousekeepingTaskUseCase createTask;
    private final RoomReadinessUseCase readinessUseCase;

    public BookingEventListener(BookingQueryUseCase bookingQuery,
                                CreateHousekeepingTaskUseCase createTask,
                                RoomReadinessUseCase readinessUseCase) {
        this.bookingQuery = bookingQuery;
        this.createTask = createTask;
        this.readinessUseCase = readinessUseCase;
    }

    @EventListener
    public void onCheckout(GuestCheckedOutEvent event) {
        bookingQuery.findReservationById(event.reservationId()).ifPresentOrElse(
                reservation -> {
                    readinessUseCase.markDirty(reservation.roomId());
                    createTask.createTask(new CreateHousekeepingTaskCommand(
                            reservation.roomId(),
                            TaskType.TURNOVER,
                            TaskPriority.HIGH,
                            LocalDateTime.now(),
                            "Post-checkout turnover for reservation " + reservation.codeReservation()));
                    log.info("Housekeeping TURNOVER task created for room {} after checkout of reservation {}",
                            reservation.roomId(), reservation.codeReservation());
                },
                () -> log.warn("Checkout event received but reservation {} not found", event.reservationId())
        );
    }
}
