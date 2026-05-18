package com.toltect.hotelplatform.billing.infrastructure.persistence.entity;

import com.toltect.hotelplatform.billing.domain.model.InvoiceStatus;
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
@Table(name = "facture")
public class InvoiceJpaEntity {
    @Id
    private UUID id;
    @Column(name = "sejour_id")
    private UUID stayId;
    @Column(name = "numero_facture", nullable = false, unique = true)
    private String numeroFacture;
    @Column(name = "date_emission", nullable = false)
    private OffsetDateTime dateEmission;
    @Column(name = "montant_ht", nullable = false, precision = 19, scale = 4)
    private BigDecimal montantHt;
    @Column(name = "montant_tva", nullable = false, precision = 19, scale = 4)
    private BigDecimal montantTva;
    @Column(name = "montant_ttc", nullable = false, precision = 19, scale = 4)
    private BigDecimal montantTtc;
    @Column(nullable = false, length = 3)
    private String devise;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InvoiceStatus statut;
    @Column(nullable = false)
    private OffsetDateTime createdAt;
    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getStayId() { return stayId; }
    public void setStayId(UUID stayId) { this.stayId = stayId; }
    public String getNumeroFacture() { return numeroFacture; }
    public void setNumeroFacture(String numeroFacture) { this.numeroFacture = numeroFacture; }
    public OffsetDateTime getDateEmission() { return dateEmission; }
    public void setDateEmission(OffsetDateTime dateEmission) { this.dateEmission = dateEmission; }
    public BigDecimal getMontantHt() { return montantHt; }
    public void setMontantHt(BigDecimal montantHt) { this.montantHt = montantHt; }
    public BigDecimal getMontantTva() { return montantTva; }
    public void setMontantTva(BigDecimal montantTva) { this.montantTva = montantTva; }
    public BigDecimal getMontantTtc() { return montantTtc; }
    public void setMontantTtc(BigDecimal montantTtc) { this.montantTtc = montantTtc; }
    public String getDevise() { return devise; }
    public void setDevise(String devise) { this.devise = devise; }
    public InvoiceStatus getStatut() { return statut; }
    public void setStatut(InvoiceStatus statut) { this.statut = statut; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
