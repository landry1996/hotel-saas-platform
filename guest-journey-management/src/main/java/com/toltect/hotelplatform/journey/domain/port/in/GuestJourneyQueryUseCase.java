package com.toltect.hotelplatform.journey.domain.port.in;

import com.toltect.hotelplatform.journey.application.dto.*;

import java.util.List;
import java.util.UUID;

public interface GuestJourneyQueryUseCase {
    DigitalCheckInDto getCheckIn(UUID reservationId);
    DigitalCheckOutDto getCheckOut(UUID reservationId);
    List<GuestMessageDto> getMessageThread(UUID stayId);
    List<RoomServiceOrderDto> getOrders(UUID reservationId);
    List<UpsellSuggestionDto> getSuggestions(UUID guestId);
}
