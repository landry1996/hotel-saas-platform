package com.toltect.hotelplatform.event.application.service;

import com.toltect.hotelplatform.event.application.command.BookEventCommand;
import com.toltect.hotelplatform.event.application.command.CreateHotelEventCommand;
import com.toltect.hotelplatform.event.application.dto.EventBookingDto;
import com.toltect.hotelplatform.event.application.dto.HotelEventDto;
import com.toltect.hotelplatform.event.domain.model.*;
import com.toltect.hotelplatform.event.domain.port.in.*;
import com.toltect.hotelplatform.event.domain.port.out.*;
import com.toltect.hotelplatform.shared.kernel.exception.BusinessException;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class EventApplicationService implements CreateHotelEventUseCase, CancelHotelEventUseCase,
        BookEventUseCase, EventQueryUseCase {

    private final SaveHotelEventPort saveEventPort;
    private final LoadHotelEventPort loadEventPort;
    private final SaveEventBookingPort saveBookingPort;
    private final LoadEventBookingPort loadBookingPort;

    @Override
    public HotelEventDto createEvent(CreateHotelEventCommand command) {
        OffsetDateTime now = OffsetDateTime.now();
        HotelEvent event = new HotelEvent(UUID.randomUUID(), command.name(), command.description(),
                command.venue(), command.maxCapacity(), command.pricePerPerson(), command.currency(),
                HotelEventStatus.SCHEDULED, command.startAt(), command.endAt(), now, now);
        return toDto(saveEventPort.save(event));
    }

    @Override
    public HotelEventDto cancelEvent(UUID eventId) {
        HotelEvent existing = loadEventPort.loadById(eventId)
                .orElseThrow(() -> new NotFoundException("Event not found: " + eventId));
        OffsetDateTime now = OffsetDateTime.now();
        HotelEvent cancelled = new HotelEvent(existing.id(), existing.name(), existing.description(),
                existing.venue(), existing.maxCapacity(), existing.pricePerPerson(), existing.currency(),
                HotelEventStatus.CANCELLED, existing.startAt(), existing.endAt(), existing.createdAt(), now);
        return toDto(saveEventPort.save(cancelled));
    }

    @Override
    public EventBookingDto bookEvent(BookEventCommand command) {
        HotelEvent event = loadEventPort.loadById(command.eventId())
                .orElseThrow(() -> new NotFoundException("Event not found: " + command.eventId()));
        if (event.status() == HotelEventStatus.CANCELLED) {
            throw new BusinessException("Cannot book a cancelled event");
        }
        int bookedSeats = loadBookingPort.loadByEventId(command.eventId()).stream()
                .filter(b -> b.status() == EventBookingStatus.CONFIRMED)
                .mapToInt(EventBooking::seats).sum();
        EventBookingStatus status = (bookedSeats + command.seats() <= event.maxCapacity())
                ? EventBookingStatus.CONFIRMED : EventBookingStatus.WAITLISTED;
        OffsetDateTime now = OffsetDateTime.now();
        EventBooking booking = new EventBooking(UUID.randomUUID(), command.eventId(), command.guestId(),
                command.seats(), status, now, now, now);
        return toDto(saveBookingPort.save(booking));
    }

    @Override
    public EventBookingDto cancelBooking(UUID bookingId) {
        EventBooking existing = loadBookingPort.loadById(bookingId)
                .orElseThrow(() -> new NotFoundException("Event booking not found: " + bookingId));
        OffsetDateTime now = OffsetDateTime.now();
        EventBooking cancelled = new EventBooking(existing.id(), existing.eventId(), existing.guestId(),
                existing.seats(), EventBookingStatus.CANCELLED, existing.bookedAt(), existing.createdAt(), now);
        return toDto(saveBookingPort.save(cancelled));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<HotelEventDto> findById(UUID id) {
        return loadEventPort.loadById(id).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HotelEventDto> listAll() {
        return loadEventPort.loadAll().stream().map(this::toDto).toList();
    }

    private HotelEventDto toDto(HotelEvent e) {
        return new HotelEventDto(e.id(), e.name(), e.description(), e.venue(), e.maxCapacity(),
                e.pricePerPerson(), e.currency(), e.status(), e.startAt(), e.endAt(), e.createdAt(), e.updatedAt());
    }

    private EventBookingDto toDto(EventBooking b) {
        return new EventBookingDto(b.id(), b.eventId(), b.guestId(), b.seats(), b.status(),
                b.bookedAt(), b.createdAt(), b.updatedAt());
    }
}
