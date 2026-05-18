package com.toltect.hotelplatform.journey.infrastructure.messaging;

import com.toltect.hotelplatform.booking.domain.event.GuestCheckedInEvent;
import com.toltect.hotelplatform.booking.domain.port.in.BookingQueryUseCase;
import com.toltect.hotelplatform.journey.application.command.CreateUpsellSuggestionCommand;
import com.toltect.hotelplatform.journey.application.command.SendGuestMessageCommand;
import com.toltect.hotelplatform.journey.domain.model.MessageDirection;
import com.toltect.hotelplatform.journey.domain.model.UpsellType;
import com.toltect.hotelplatform.journey.domain.port.in.InRoomMessagingUseCase;
import com.toltect.hotelplatform.journey.domain.port.in.UpsellUseCase;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Component("journeyBookingEventListener")
public class BookingEventListener {

    private final BookingQueryUseCase bookingQueryUseCase;
    private final InRoomMessagingUseCase messagingUseCase;
    private final UpsellUseCase upsellUseCase;

    public BookingEventListener(BookingQueryUseCase bookingQueryUseCase,
                                InRoomMessagingUseCase messagingUseCase,
                                UpsellUseCase upsellUseCase) {
        this.bookingQueryUseCase = bookingQueryUseCase;
        this.messagingUseCase = messagingUseCase;
        this.upsellUseCase = upsellUseCase;
    }

    @Async
    @EventListener
    public void onGuestCheckedIn(GuestCheckedInEvent event) {
        bookingQueryUseCase.findReservationById(event.reservationId()).ifPresent(reservation -> {
            messagingUseCase.sendMessage(new SendGuestMessageCommand(
                    reservation.guestId(),
                    event.stayId(),
                    MessageDirection.HOTEL_TO_GUEST,
                    "Welcome! We're delighted to have you with us. How can we make your stay perfect?",
                    null
            ));

            OffsetDateTime expiresAt = OffsetDateTime.now().plusHours(24);

            upsellUseCase.suggestUpsell(new CreateUpsellSuggestionCommand(
                    reservation.guestId(), event.reservationId(),
                    UpsellType.SPA_TREATMENT,
                    "Relaxing Spa Package",
                    "Enjoy a 60-minute massage and access to our wellness facilities.",
                    new BigDecimal("89.00"), "EUR", expiresAt
            ));

            upsellUseCase.suggestUpsell(new CreateUpsellSuggestionCommand(
                    reservation.guestId(), event.reservationId(),
                    UpsellType.DINING_PACKAGE,
                    "Gourmet Dinner for Two",
                    "Candlelit dinner with wine pairing at our award-winning restaurant.",
                    new BigDecimal("120.00"), "EUR", expiresAt
            ));

            upsellUseCase.suggestUpsell(new CreateUpsellSuggestionCommand(
                    reservation.guestId(), event.reservationId(),
                    UpsellType.LATE_CHECKOUT,
                    "Late Checkout — 2 PM",
                    "Extend your stay until 2 PM and make the most of your last day.",
                    new BigDecimal("30.00"), "EUR", expiresAt
            ));
        });
    }
}
