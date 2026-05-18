package com.toltect.hotelplatform.inventory.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "type_chambre")
public class TypeChambreJpaEntity {
    @Id
    private UUID id;

    @Column(name = "code_type", nullable = false, length = 50, unique = true)
    private String codeType;

    @Column(name = "libelle_type", nullable = false, length = 120)
    private String libelleType;

    @Column(name = "capacite_adultes", nullable = false)
    private Integer capaciteAdultes;

    @Column(name = "capacite_enfants", nullable = false)
    private Integer capaciteEnfants = 0;

    @Column(name = "prix_base", nullable = false)
    private BigDecimal prixBase;

    @Column(name = "devise_base", nullable = false, length = 3)
    private String deviseBase;

    @Column(nullable = false)
    private boolean actif = true;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();
}
