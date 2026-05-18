package com.toltect.hotelplatform.booking.infrastructure.messaging;

import com.toltect.hotelplatform.booking.domain.event.GuestCheckedInEvent;
import com.toltect.hotelplatform.booking.domain.event.GuestCheckedOutEvent;
import com.toltect.hotelplatform.booking.domain.event.ReservationCancelledEvent;
import com.toltect.hotelplatform.booking.domain.event.ReservationCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class BookingDomainEventLogListener {
    private static final Logger log = LoggerFactory.getLogger(BookingDomainEventLogListener.class);

    @EventListener
    public void onReservationCreated(ReservationCreatedEvent event) {
        log.info("Reservation created: reservationId={}, guestId={}, roomId={}", event.reservationId(), event.guestId(), event.roomId());
    }

    @EventListener
    public void onGuestCheckedIn(GuestCheckedInEvent event) {
        log.info("Guest checked-in: stayId={}, reservationId={}", event.stayId(), event.reservationId());
    }

    @EventListener
    public void onGuestCheckedOut(GuestCheckedOutEvent event) {
        log.info("Guest checked-out: stayId={}, reservationId={}", event.stayId(), event.reservationId());
    }

    @EventListener
    public void onReservationCancelled(ReservationCancelledEvent event) {
        log.info("Reservation cancelled: reservationId={}, guestId={}, roomId={}", event.reservationId(), event.guestId(), event.roomId());
    }
}
