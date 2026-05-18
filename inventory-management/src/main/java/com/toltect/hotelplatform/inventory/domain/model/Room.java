package com.toltect.hotelplatform.inventory.domain.model;

import com.toltect.hotelplatform.shared.kernel.exception.BusinessException;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public class Room {
    private final UUID id;
    private final UUID roomTypeId;
    private final String numeroChambre;
    private final Integer etage;
    private final String aile;
    private final RoomStatus statut;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public Room(UUID id, UUID roomTypeId, String numeroChambre, Integer etage, String aile,
                RoomStatus statut, OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        if (numeroChambre == null || numeroChambre.isBlank()) throw new BusinessException("Le numéro de chambre est obligatoire.");
        this.id = Objects.requireNonNull(id);
        this.roomTypeId = Objects.requireNonNull(roomTypeId);
        this.numeroChambre = numeroChambre;
        this.etage = etage;
        this.aile = aile;
        this.statut = statut == null ? RoomStatus.AVAILABLE : statut;
        this.createdAt = createdAt == null ? OffsetDateTime.now() : createdAt;
        this.updatedAt = updatedAt == null ? this.createdAt : updatedAt;
    }
    public UUID id() { return id; }
    public UUID roomTypeId() { return roomTypeId; }
    public String numeroChambre() { return numeroChambre; }
    public Integer etage() { return etage; }
    public String aile() { return aile; }
    public RoomStatus statut() { return statut; }
    public OffsetDateTime createdAt() { return createdAt; }
    public OffsetDateTime updatedAt() { return updatedAt; }
}
