package com.toltect.hotelplatform.event.infrastructure.web;

import com.toltect.hotelplatform.event.application.command.BookEventCommand;
import com.toltect.hotelplatform.event.application.command.CreateHotelEventCommand;
import com.toltect.hotelplatform.event.application.dto.EventBookingDto;
import com.toltect.hotelplatform.event.application.dto.HotelEventDto;
import com.toltect.hotelplatform.event.domain.port.in.*;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final CreateHotelEventUseCase createEventUseCase;
    private final CancelHotelEventUseCase cancelEventUseCase;
    private final BookEventUseCase bookEventUseCase;
    private final EventQueryUseCase queryUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HotelEventDto createEvent(@Valid @RequestBody CreateHotelEventCommand command) {
        return createEventUseCase.createEvent(command);
    }

    @GetMapping
    public List<HotelEventDto> listEvents() {
        return queryUseCase.listAll();
    }

    @GetMapping("/{id}")
    public HotelEventDto getEvent(@PathVariable UUID id) {
        return queryUseCase.findById(id)
                .orElseThrow(() -> new NotFoundException("Event not found: " + id));
    }

    @PostMapping("/{id}/cancel")
    public HotelEventDto cancelEvent(@PathVariable UUID id) {
        return cancelEventUseCase.cancelEvent(id);
    }

    @PostMapping("/{id}/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public EventBookingDto bookEvent(@PathVariable UUID id, @Valid @RequestBody BookEventCommand command) {
        return bookEventUseCase.bookEvent(new BookEventCommand(id, command.guestId(), command.seats()));
    }

    @PostMapping("/bookings/{bookingId}/cancel")
    public EventBookingDto cancelBooking(@PathVariable UUID bookingId) {
        return bookEventUseCase.cancelBooking(bookingId);
    }
}
