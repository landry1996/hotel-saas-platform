package com.toltect.hotelplatform.guest.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "client")
public class ClientJpaEntity {
    @Id
    private UUID id;

    @Column(nullable = false, length = 40)
    private String status;

    @Column(length = 120)
    private String nom;

    @Column(length = 120)
    private String prenom;

    @Column(length = 180)
    private String email;

    @Column(length = 40)
    private String telephone;

    @Column(length = 80)
    private String nationalite;

    @Column(name = "piece_identite_type", length = 50)
    private String pieceIdentiteType;

    @Column(name = "piece_identite_numero", length = 80)
    private String pieceIdentiteNumero;

    @Column(name = "preference_langue", length = 10)
    private String preferenceLangue;

    @Column(name = "notes_internes")
    private String notesInternes;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();
}
