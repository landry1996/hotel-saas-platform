package com.toltect.hotelplatform.journey.application.service;

import com.toltect.hotelplatform.journey.application.dto.*;
import com.toltect.hotelplatform.journey.domain.model.*;
import com.toltect.hotelplatform.journey.domain.port.in.GuestJourneyQueryUseCase;
import com.toltect.hotelplatform.journey.domain.port.out.*;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class GuestJourneyQueryService implements GuestJourneyQueryUseCase {

    private final LoadDigitalCheckInPort loadCheckIn;
    private final LoadDigitalCheckOutPort loadCheckOut;
    private final LoadGuestMessagePort loadMessage;
    private final LoadRoomServiceOrderPort loadOrder;
    private final LoadUpsellSuggestionPort loadUpsell;

    public GuestJourneyQueryService(LoadDigitalCheckInPort loadCheckIn,
                                    LoadDigitalCheckOutPort loadCheckOut,
                                    LoadGuestMessagePort loadMessage,
                                    LoadRoomServiceOrderPort loadOrder,
                                    LoadUpsellSuggestionPort loadUpsell) {
        this.loadCheckIn = loadCheckIn;
        this.loadCheckOut = loadCheckOut;
        this.loadMessage = loadMessage;
        this.loadOrder = loadOrder;
        this.loadUpsell = loadUpsell;
    }

    @Override
    public DigitalCheckInDto getCheckIn(UUID reservationId) {
        return loadCheckIn.loadByReservationId(reservationId)
                .map(c -> new DigitalCheckInDto(c.id(), c.reservationId(), c.guestId(), c.status(),
                        c.estimatedArrivalTime(), c.documentVerified(), c.preferenceNotes(),
                        c.submittedAt(), c.confirmedAt(), c.createdAt()))
                .orElse(null);
    }

    @Override
    public DigitalCheckOutDto getCheckOut(UUID reservationId) {
        return loadCheckOut.loadByReservationId(reservationId)
                .map(c -> new DigitalCheckOutDto(c.id(), c.reservationId(), c.guestId(), c.status(),
                        c.requestedCheckoutTime(), c.feedbackNote(), c.requestedAt(), c.confirmedAt(), c.createdAt()))
                .orElse(null);
    }

    @Override
    public List<GuestMessageDto> getMessageThread(UUID stayId) {
        return loadMessage.loadByStayId(stayId).stream()
                .map(m -> new GuestMessageDto(m.id(), m.guestId(), m.stayId(), m.direction(),
                        m.content(), m.status(), m.parentMessageId(), m.sentAt(), m.readAt(), m.createdAt()))
                .toList();
    }

    @Override
    public List<RoomServiceOrderDto> getOrders(UUID reservationId) {
        return loadOrder.loadByReservationId(reservationId).stream()
                .map(o -> getRoomServiceOrderDto(o))
                .toList();
    }

    @NotNull
    static RoomServiceOrderDto getRoomServiceOrderDto(RoomServiceOrder o) {
        List<RoomServiceItemDto> items = o.items().stream()
                .map(i -> new RoomServiceItemDto(i.itemCode(), i.itemName(), i.quantity(), i.notes()))
                .toList();
        return new RoomServiceOrderDto(o.id(), o.guestId(), o.roomId(), o.reservationId(),
                items, o.status(), o.deliveryNotes(), o.requestedAt(), o.confirmedAt(), o.deliveredAt(), o.createdAt());
    }

    @Override
    public List<UpsellSuggestionDto> getSuggestions(UUID guestId) {
        return loadUpsell.loadByGuestId(guestId).stream()
                .map(s -> new UpsellSuggestionDto(s.id(), s.guestId(), s.reservationId(), s.type(), s.title(),
                        s.description(), s.offerPrice(), s.currency(), s.status(), s.expiresAt(), s.respondedAt(), s.createdAt()))
                .toList();
    }
}
