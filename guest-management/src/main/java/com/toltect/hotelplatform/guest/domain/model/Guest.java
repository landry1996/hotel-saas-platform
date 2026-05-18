package com.toltect.hotelplatform.guest.domain.model;

import com.toltect.hotelplatform.shared.kernel.exception.BusinessException;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public class Guest {
    private final UUID id;
    private final String nom;
    private final String prenom;
    private final String email;
    private final String telephone;
    private final String nationalite;
    private final String pieceIdentiteType;
    private final String pieceIdentiteNumero;
    private final String preferenceLangue;
    private final String notesInternes;
    private final GuestStatus status;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public Guest(UUID id,
                 String nom,
                 String prenom,
                 String email,
                 String telephone,
                 String nationalite,
                 String pieceIdentiteType,
                 String pieceIdentiteNumero,
                 String preferenceLangue,
                 String notesInternes,
                 GuestStatus status,
                 OffsetDateTime createdAt,
                 OffsetDateTime updatedAt) {
        if (isBlank(nom)) {
            throw new BusinessException("Le nom du client est obligatoire.");
        }
        this.id = Objects.requireNonNull(id);
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
        this.nationalite = nationalite;
        this.pieceIdentiteType = pieceIdentiteType;
        this.pieceIdentiteNumero = pieceIdentiteNumero;
        this.preferenceLangue = preferenceLangue;
        this.notesInternes = notesInternes;
        this.status = status == null ? GuestStatus.ACTIVE : status;
        this.createdAt = createdAt == null ? OffsetDateTime.now() : createdAt;
        this.updatedAt = updatedAt == null ? this.createdAt : updatedAt;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public UUID id() { return id; }
    public String nom() { return nom; }
    public String prenom() { return prenom; }
    public String email() { return email; }
    public String telephone() { return telephone; }
    public String nationalite() { return nationalite; }
    public String pieceIdentiteType() { return pieceIdentiteType; }
    public String pieceIdentiteNumero() { return pieceIdentiteNumero; }
    public String preferenceLangue() { return preferenceLangue; }
    public String notesInternes() { return notesInternes; }
    public GuestStatus status() { return status; }
    public OffsetDateTime createdAt() { return createdAt; }
    public OffsetDateTime updatedAt() { return updatedAt; }
}
