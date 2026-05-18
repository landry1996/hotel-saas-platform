package com.toltect.hotelplatform.event.domain.port.in;

import com.toltect.hotelplatform.event.application.command.BookEventCommand;
import com.toltect.hotelplatform.event.application.dto.EventBookingDto;

public interface BookEventUseCase {
    EventBookingDto bookEvent(BookEventCommand command);
    EventBookingDto cancelBooking(java.util.UUID bookingId);
}
