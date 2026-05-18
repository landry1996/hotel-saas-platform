package com.toltect.hotelplatform.booking.domain.model;

import com.toltect.hotelplatform.shared.kernel.exception.BusinessException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public class Reservation {
    private final UUID id;
    private final UUID guestId;
    private final UUID roomId;
    private final String codeReservation;
    private final OffsetDateTime dateReservation;
    private final LocalDate dateArriveePrevue;
    private final LocalDate dateDepartPrevue;
    private final int nombreAdultes;
    private final int nombreEnfants;
    private final ReservationStatus statut;
    private final BigDecimal montantTotal;
    private final String devise;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public Reservation(UUID id, UUID guestId, UUID roomId, String codeReservation, OffsetDateTime dateReservation,
                       LocalDate dateArriveePrevue, LocalDate dateDepartPrevue, int nombreAdultes, int nombreEnfants,
                       ReservationStatus statut, BigDecimal montantTotal, String devise, OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        if (dateArriveePrevue == null || dateDepartPrevue == null || !dateArriveePrevue.isBefore(dateDepartPrevue)) {
            throw new BusinessException("Les dates de réservation sont invalides.");
        }
        if (nombreAdultes < 1) {
            throw new BusinessException("Au moins un adulte est requis.");
        }
        this.id = Objects.requireNonNull(id);
        this.guestId = Objects.requireNonNull(guestId);
        this.roomId = Objects.requireNonNull(roomId);
        this.codeReservation = Objects.requireNonNull(codeReservation);
        this.dateReservation = dateReservation == null ? OffsetDateTime.now() : dateReservation;
        this.dateArriveePrevue = dateArriveePrevue;
        this.dateDepartPrevue = dateDepartPrevue;
        this.nombreAdultes = nombreAdultes;
        this.nombreEnfants = nombreEnfants;
        this.statut = statut == null ? ReservationStatus.CONFIRMED : statut;
        this.montantTotal = montantTotal == null ? BigDecimal.ZERO : montantTotal;
        this.devise = devise == null ? "MUR" : devise;
        this.createdAt = createdAt == null ? this.dateReservation : createdAt;
        this.updatedAt = updatedAt == null ? this.createdAt : updatedAt;
    }

    public UUID id() { return id; }
    public UUID guestId() { return guestId; }
    public UUID roomId() { return roomId; }
    public String codeReservation() { return codeReservation; }
    public OffsetDateTime dateReservation() { return dateReservation; }
    public LocalDate dateArriveePrevue() { return dateArriveePrevue; }
    public LocalDate dateDepartPrevue() { return dateDepartPrevue; }
    public int nombreAdultes() { return nombreAdultes; }
    public int nombreEnfants() { return nombreEnfants; }
    public ReservationStatus statut() { return statut; }
    public BigDecimal montantTotal() { return montantTotal; }
    public String devise() { return devise; }
    public OffsetDateTime createdAt() { return createdAt; }
    public OffsetDateTime updatedAt() { return updatedAt; }
}
