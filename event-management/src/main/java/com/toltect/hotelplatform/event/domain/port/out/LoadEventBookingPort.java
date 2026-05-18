package com.toltect.hotelplatform.event.domain.port.out;

import com.toltect.hotelplatform.event.domain.model.EventBooking;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadEventBookingPort {
    Optional<EventBooking> loadById(UUID id);
    List<EventBooking> loadByEventId(UUID eventId);
}
