package com.toltect.hotelplatform.inventory.domain.model;

import com.toltect.hotelplatform.shared.kernel.exception.BusinessException;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public class RoomType {
    private final UUID id;
    private final String codeType;
    private final String libelleType;
    private final int capaciteAdultes;
    private final int capaciteEnfants;
    private final BigDecimal prixBase;
    private final String deviseBase;
    private final boolean actif;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public RoomType(UUID id, String codeType, String libelleType, int capaciteAdultes, int capaciteEnfants,
                    BigDecimal prixBase, String deviseBase, boolean actif, OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        if (codeType == null || codeType.isBlank()) throw new BusinessException("Le code type est obligatoire.");
        if (libelleType == null || libelleType.isBlank()) throw new BusinessException("Le libellé type est obligatoire.");
        this.id = Objects.requireNonNull(id);
        this.codeType = codeType;
        this.libelleType = libelleType;
        this.capaciteAdultes = capaciteAdultes;
        this.capaciteEnfants = capaciteEnfants;
        this.prixBase = prixBase;
        this.deviseBase = deviseBase;
        this.actif = actif;
        this.createdAt = createdAt == null ? OffsetDateTime.now() : createdAt;
        this.updatedAt = updatedAt == null ? this.createdAt : updatedAt;
    }
    public UUID id() { return id; }
    public String codeType() { return codeType; }
    public String libelleType() { return libelleType; }
    public int capaciteAdultes() { return capaciteAdultes; }
    public int capaciteEnfants() { return capaciteEnfants; }
    public BigDecimal prixBase() { return prixBase; }
    public String deviseBase() { return deviseBase; }
    public boolean actif() { return actif; }
    public OffsetDateTime createdAt() { return createdAt; }
    public OffsetDateTime updatedAt() { return updatedAt; }
}
