package com.toltect.hotelplatform.billing.infrastructure.persistence.entity;

import com.toltect.hotelplatform.billing.domain.model.PaymentMethod;
import com.toltect.hotelplatform.billing.domain.model.PaymentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "paiement")
public class PaymentJpaEntity {
    @Id
    private UUID id;
    @Column(name = "reservation_id", nullable = false)
    private UUID reservationId;
    @Column(name = "reference_paiement", nullable = false, unique = true)
    private String referencePaiement;
    @Column(name = "date_paiement", nullable = false)
    private OffsetDateTime datePaiement;
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal montant;
    @Column(nullable = false, length = 3)
    private String devise;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod methode;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus statut;
    @Column(nullable = false)
    private OffsetDateTime createdAt;
    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getReservationId() { return reservationId; }
    public void setReservationId(UUID reservationId) { this.reservationId = reservationId; }
    public String getReferencePaiement() { return referencePaiement; }
    public void setReferencePaiement(String referencePaiement) { this.referencePaiement = referencePaiement; }
    public OffsetDateTime getDatePaiement() { return datePaiement; }
    public void setDatePaiement(OffsetDateTime datePaiement) { this.datePaiement = datePaiement; }
    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }
    public String getDevise() { return devise; }
    public void setDevise(String devise) { this.devise = devise; }
    public PaymentMethod getMethode() { return methode; }
    public void setMethode(PaymentMethod methode) { this.methode = methode; }
    public PaymentStatus getStatut() { return statut; }
    public void setStatut(PaymentStatus statut) { this.statut = statut; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
