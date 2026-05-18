package com.toltect.hotelplatform.event.domain.port.out;

import com.toltect.hotelplatform.event.domain.model.EventBooking;

public interface SaveEventBookingPort {
    EventBooking save(EventBooking booking);
}
