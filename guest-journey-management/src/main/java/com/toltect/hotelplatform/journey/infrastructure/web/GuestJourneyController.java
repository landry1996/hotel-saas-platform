package com.toltect.hotelplatform.journey.infrastructure.web;

import com.toltect.hotelplatform.journey.application.command.*;
import com.toltect.hotelplatform.journey.application.dto.*;
import com.toltect.hotelplatform.journey.domain.port.in.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/guest-journey")
public class GuestJourneyController {

    private final MobileCheckInUseCase checkInUseCase;
    private final MobileCheckOutUseCase checkOutUseCase;
    private final RoomServiceUseCase roomServiceUseCase;
    private final UpsellUseCase upsellUseCase;
    private final GuestJourneyQueryUseCase queryUseCase;

    public GuestJourneyController(MobileCheckInUseCase checkInUseCase,
                                  MobileCheckOutUseCase checkOutUseCase,
                                  RoomServiceUseCase roomServiceUseCase,
                                  UpsellUseCase upsellUseCase,
                                  GuestJourneyQueryUseCase queryUseCase) {
        this.checkInUseCase = checkInUseCase;
        this.checkOutUseCase = checkOutUseCase;
        this.roomServiceUseCase = roomServiceUseCase;
        this.upsellUseCase = upsellUseCase;
        this.queryUseCase = queryUseCase;
    }

    // ── Check-In ──────────────────────────────────────────────────────────────

    @PostMapping("/check-in")
    @ResponseStatus(HttpStatus.CREATED)
    public DigitalCheckInDto submitCheckIn(@RequestBody SubmitMobileCheckInCommand command) {
        return checkInUseCase.submitCheckIn(command);
    }

    @PostMapping("/check-in/{checkInId}/confirm")
    public DigitalCheckInDto confirmCheckIn(@PathVariable UUID checkInId) {
        return checkInUseCase.confirmCheckIn(checkInId);
    }

    @PostMapping("/check-in/{checkInId}/cancel")
    public DigitalCheckInDto cancelCheckIn(@PathVariable UUID checkInId) {
        return checkInUseCase.cancelCheckIn(checkInId);
    }

    @GetMapping("/check-in/reservation/{reservationId}")
    public DigitalCheckInDto getCheckIn(@PathVariable UUID reservationId) {
        return queryUseCase.getCheckIn(reservationId);
    }

    // ── Check-Out ─────────────────────────────────────────────────────────────

    @PostMapping("/check-out")
    @ResponseStatus(HttpStatus.CREATED)
    public DigitalCheckOutDto requestCheckOut(@RequestBody RequestMobileCheckOutCommand command) {
        return checkOutUseCase.requestCheckOut(command);
    }

    @PostMapping("/check-out/{checkOutId}/confirm")
    public DigitalCheckOutDto confirmCheckOut(@PathVariable UUID checkOutId) {
        return checkOutUseCase.confirmCheckOut(checkOutId);
    }

    @GetMapping("/check-out/reservation/{reservationId}")
    public DigitalCheckOutDto getCheckOut(@PathVariable UUID reservationId) {
        return queryUseCase.getCheckOut(reservationId);
    }

    // ── Room Service ──────────────────────────────────────────────────────────

    @PostMapping("/room-service/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public RoomServiceOrderDto placeOrder(@RequestBody PlaceRoomServiceOrderCommand command) {
        return roomServiceUseCase.placeOrder(command);
    }

    @PostMapping("/room-service/orders/{orderId}/confirm")
    public RoomServiceOrderDto confirmOrder(@PathVariable UUID orderId) {
        return roomServiceUseCase.confirmOrder(orderId);
    }

    @PostMapping("/room-service/orders/{orderId}/deliver")
    public RoomServiceOrderDto markDelivered(@PathVariable UUID orderId) {
        return roomServiceUseCase.markDelivered(orderId);
    }

    @PostMapping("/room-service/orders/{orderId}/cancel")
    public RoomServiceOrderDto cancelOrder(@PathVariable UUID orderId) {
        return roomServiceUseCase.cancelOrder(orderId);
    }

    @GetMapping("/room-service/reservation/{reservationId}")
    public List<RoomServiceOrderDto> getOrders(@PathVariable UUID reservationId) {
        return queryUseCase.getOrders(reservationId);
    }

    // ── Upsell ────────────────────────────────────────────────────────────────

    @PostMapping("/upsell")
    @ResponseStatus(HttpStatus.CREATED)
    public UpsellSuggestionDto suggestUpsell(@RequestBody CreateUpsellSuggestionCommand command) {
        return upsellUseCase.suggestUpsell(command);
    }

    @PostMapping("/upsell/{suggestionId}/accept")
    public UpsellSuggestionDto acceptSuggestion(@PathVariable UUID suggestionId) {
        return upsellUseCase.acceptSuggestion(suggestionId);
    }

    @PostMapping("/upsell/{suggestionId}/decline")
    public UpsellSuggestionDto declineSuggestion(@PathVariable UUID suggestionId) {
        return upsellUseCase.declineSuggestion(suggestionId);
    }

    @GetMapping("/upsell/guest/{guestId}")
    public List<UpsellSuggestionDto> getSuggestions(@PathVariable UUID guestId) {
        return queryUseCase.getSuggestions(guestId);
    }
}
