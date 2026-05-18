package com.toltect.hotelplatform.journey.infrastructure.persistence.entity;

import com.toltect.hotelplatform.journey.domain.model.DigitalCheckOutStatus;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "digital_check_out")
public class DigitalCheckOutJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "uuid")
    private UUID id;

    @Column(name = "reservation_id", nullable = false, columnDefinition = "uuid")
    private UUID reservationId;

    @Column(name = "guest_id", nullable = false, columnDefinition = "uuid")
    private UUID guestId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DigitalCheckOutStatus status;

    @Column(name = "requested_checkout_time")
    private OffsetDateTime requestedCheckoutTime;

    @Column(name = "feedback_note")
    private String feedbackNote;

    @Column(name = "requested_at")
    private OffsetDateTime requestedAt;

    @Column(name = "confirmed_at")
    private OffsetDateTime confirmedAt;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public DigitalCheckOutJpaEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getReservationId() { return reservationId; }
    public void setReservationId(UUID reservationId) { this.reservationId = reservationId; }
    public UUID getGuestId() { return guestId; }
    public void setGuestId(UUID guestId) { this.guestId = guestId; }
    public DigitalCheckOutStatus getStatus() { return status; }
    public void setStatus(DigitalCheckOutStatus status) { this.status = status; }
    public OffsetDateTime getRequestedCheckoutTime() { return requestedCheckoutTime; }
    public void setRequestedCheckoutTime(OffsetDateTime requestedCheckoutTime) { this.requestedCheckoutTime = requestedCheckoutTime; }
    public String getFeedbackNote() { return feedbackNote; }
    public void setFeedbackNote(String feedbackNote) { this.feedbackNote = feedbackNote; }
    public OffsetDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(OffsetDateTime requestedAt) { this.requestedAt = requestedAt; }
    public OffsetDateTime getConfirmedAt() { return confirmedAt; }
    public void setConfirmedAt(OffsetDateTime confirmedAt) { this.confirmedAt = confirmedAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
