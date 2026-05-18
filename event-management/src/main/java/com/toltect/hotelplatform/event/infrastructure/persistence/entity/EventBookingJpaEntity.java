package com.toltect.hotelplatform.event.infrastructure.persistence.entity;

import com.toltect.hotelplatform.event.domain.model.EventBookingStatus;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "event_booking")
public class EventBookingJpaEntity {
    @Id private UUID id;
    @Column(name = "event_id", nullable = false) private UUID eventId;
    @Column(name = "guest_id", nullable = false) private UUID guestId;
    @Column(nullable = false) private int seats;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private EventBookingStatus status;
    @Column(name = "booked_at", nullable = false) private OffsetDateTime bookedAt;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private OffsetDateTime updatedAt;

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getEventId() { return eventId; } public void setEventId(UUID eventId) { this.eventId = eventId; }
    public UUID getGuestId() { return guestId; } public void setGuestId(UUID guestId) { this.guestId = guestId; }
    public int getSeats() { return seats; } public void setSeats(int seats) { this.seats = seats; }
    public EventBookingStatus getStatus() { return status; } public void setStatus(EventBookingStatus status) { this.status = status; }
    public OffsetDateTime getBookedAt() { return bookedAt; } public void setBookedAt(OffsetDateTime bookedAt) { this.bookedAt = bookedAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
