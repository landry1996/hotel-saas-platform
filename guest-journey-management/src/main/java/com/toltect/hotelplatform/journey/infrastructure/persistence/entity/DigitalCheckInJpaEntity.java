package com.toltect.hotelplatform.journey.infrastructure.persistence.entity;

import com.toltect.hotelplatform.journey.domain.model.DigitalCheckInStatus;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "digital_check_in")
public class DigitalCheckInJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "uuid")
    private UUID id;

    @Column(name = "reservation_id", nullable = false, columnDefinition = "uuid")
    private UUID reservationId;

    @Column(name = "guest_id", nullable = false, columnDefinition = "uuid")
    private UUID guestId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DigitalCheckInStatus status;

    @Column(name = "estimated_arrival_time")
    private OffsetDateTime estimatedArrivalTime;

    @Column(name = "document_verified", nullable = false)
    private boolean documentVerified;

    @Column(name = "preference_notes")
    private String preferenceNotes;

    @Column(name = "submitted_at")
    private OffsetDateTime submittedAt;

    @Column(name = "confirmed_at")
    private OffsetDateTime confirmedAt;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public DigitalCheckInJpaEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getReservationId() { return reservationId; }
    public void setReservationId(UUID reservationId) { this.reservationId = reservationId; }
    public UUID getGuestId() { return guestId; }
    public void setGuestId(UUID guestId) { this.guestId = guestId; }
    public DigitalCheckInStatus getStatus() { return status; }
    public void setStatus(DigitalCheckInStatus status) { this.status = status; }
    public OffsetDateTime getEstimatedArrivalTime() { return estimatedArrivalTime; }
    public void setEstimatedArrivalTime(OffsetDateTime estimatedArrivalTime) { this.estimatedArrivalTime = estimatedArrivalTime; }
    public boolean isDocumentVerified() { return documentVerified; }
    public void setDocumentVerified(boolean documentVerified) { this.documentVerified = documentVerified; }
    public String getPreferenceNotes() { return preferenceNotes; }
    public void setPreferenceNotes(String preferenceNotes) { this.preferenceNotes = preferenceNotes; }
    public OffsetDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(OffsetDateTime submittedAt) { this.submittedAt = submittedAt; }
    public OffsetDateTime getConfirmedAt() { return confirmedAt; }
    public void setConfirmedAt(OffsetDateTime confirmedAt) { this.confirmedAt = confirmedAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
