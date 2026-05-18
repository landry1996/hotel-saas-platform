package com.toltect.hotelplatform.booking.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public class Stay {
    private final UUID id;
    private final UUID reservationId;
    private final OffsetDateTime dateCheckInReelle;
    private final OffsetDateTime dateCheckOutReelle;
    private final StayStatus statut;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public Stay(UUID id, UUID reservationId, OffsetDateTime dateCheckInReelle, OffsetDateTime dateCheckOutReelle,
                StayStatus statut, OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        this.id = id;
        this.reservationId = reservationId;
        this.dateCheckInReelle = dateCheckInReelle;
        this.dateCheckOutReelle = dateCheckOutReelle;
        this.statut = statut;
        this.createdAt = createdAt == null ? OffsetDateTime.now() : createdAt;
        this.updatedAt = updatedAt == null ? this.createdAt : updatedAt;
    }
    public UUID id() { return id; }
    public UUID reservationId() { return reservationId; }
    public OffsetDateTime dateCheckInReelle() { return dateCheckInReelle; }
    public OffsetDateTime dateCheckOutReelle() { return dateCheckOutReelle; }
    public StayStatus statut() { return statut; }
    public OffsetDateTime createdAt() { return createdAt; }
    public OffsetDateTime updatedAt() { return updatedAt; }
}
