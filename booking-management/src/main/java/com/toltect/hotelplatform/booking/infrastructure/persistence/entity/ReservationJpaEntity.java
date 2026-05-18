package com.toltect.hotelplatform.booking.infrastructure.persistence.entity;

import com.toltect.hotelplatform.guest.infrastructure.persistence.entity.ClientJpaEntity;
import com.toltect.hotelplatform.inventory.infrastructure.persistence.entity.ChambreJpaEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "reservation")
public class ReservationJpaEntity {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private ClientJpaEntity client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chambre_id", nullable = false)
    private ChambreJpaEntity chambre;

    @Column(name = "code_reservation", nullable = false, length = 50, unique = true)
    private String codeReservation;

    @Column(name = "date_reservation", nullable = false)
    private OffsetDateTime dateReservation = OffsetDateTime.now();

    @Column(name = "date_arrivee_prevue", nullable = false)
    private LocalDate dateArriveePrevue;

    @Column(name = "date_depart_prevue", nullable = false)
    private LocalDate dateDepartPrevue;

    @Column(name = "nombre_adultes", nullable = false)
    private Integer nombreAdultes;

    @Column(name = "nombre_enfants", nullable = false)
    private Integer nombreEnfants = 0;

    @Column(name = "statut", nullable = false, length = 40)
    private String statut;

    @Column(name = "montant_total", nullable = false)
    private BigDecimal montantTotal = BigDecimal.ZERO;

    @Column(nullable = false, length = 3)
    private String devise = "MUR";

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();
}
