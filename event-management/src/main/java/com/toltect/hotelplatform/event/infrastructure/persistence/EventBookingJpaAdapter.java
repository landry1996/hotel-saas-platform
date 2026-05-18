package com.toltect.hotelplatform.event.infrastructure.persistence;

import com.toltect.hotelplatform.event.domain.model.EventBooking;
import com.toltect.hotelplatform.event.domain.port.out.LoadEventBookingPort;
import com.toltect.hotelplatform.event.domain.port.out.SaveEventBookingPort;
import com.toltect.hotelplatform.event.infrastructure.persistence.entity.EventBookingJpaEntity;
import com.toltect.hotelplatform.event.infrastructure.persistence.repository.EventBookingJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class EventBookingJpaAdapter implements SaveEventBookingPort, LoadEventBookingPort {

    private final EventBookingJpaRepository repo;

    public EventBookingJpaAdapter(EventBookingJpaRepository repo) {
        this.repo = repo;
    }

    @Override public EventBooking save(EventBooking b) { return toDomain(repo.save(toEntity(b))); }
    @Override public Optional<EventBooking> loadById(UUID id) { return repo.findById(id).map(this::toDomain); }
    @Override public List<EventBooking> loadByEventId(UUID eventId) { return repo.findByEventId(eventId).stream().map(this::toDomain).toList(); }

    private EventBooking toDomain(EventBookingJpaEntity e) {
        return new EventBooking(e.getId(), e.getEventId(), e.getGuestId(), e.getSeats(),
                e.getStatus(), e.getBookedAt(), e.getCreatedAt(), e.getUpdatedAt());
    }
    private EventBookingJpaEntity toEntity(EventBooking b) {
        EventBookingJpaEntity e = new EventBookingJpaEntity();
        e.setId(b.id()); e.setEventId(b.eventId()); e.setGuestId(b.guestId()); e.setSeats(b.seats());
        e.setStatus(b.status()); e.setBookedAt(b.bookedAt()); e.setCreatedAt(b.createdAt()); e.setUpdatedAt(b.updatedAt());
        return e;
    }
}
