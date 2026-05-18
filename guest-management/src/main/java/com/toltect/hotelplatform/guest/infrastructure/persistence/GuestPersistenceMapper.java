package com.toltect.hotelplatform.guest.infrastructure.persistence;

import com.toltect.hotelplatform.guest.domain.model.Guest;
import com.toltect.hotelplatform.guest.domain.model.GuestStatus;
import com.toltect.hotelplatform.guest.infrastructure.persistence.entity.ClientJpaEntity;

public final class GuestPersistenceMapper {
    private GuestPersistenceMapper() {}

    public static Guest toDomain(ClientJpaEntity entity) {
        return new Guest(
                entity.getId(),
                entity.getNom(),
                entity.getPrenom(),
                entity.getEmail(),
                entity.getTelephone(),
                entity.getNationalite(),
                entity.getPieceIdentiteType(),
                entity.getPieceIdentiteNumero(),
                entity.getPreferenceLangue(),
                entity.getNotesInternes(),
                GuestStatus.valueOf(entity.getStatus()),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public static ClientJpaEntity toEntity(Guest guest) {
        ClientJpaEntity entity = new ClientJpaEntity();
        entity.setId(guest.id());
        entity.setNom(guest.nom());
        entity.setPrenom(guest.prenom());
        entity.setEmail(guest.email());
        entity.setTelephone(guest.telephone());
        entity.setNationalite(guest.nationalite());
        entity.setPieceIdentiteType(guest.pieceIdentiteType());
        entity.setPieceIdentiteNumero(guest.pieceIdentiteNumero());
        entity.setPreferenceLangue(guest.preferenceLangue());
        entity.setNotesInternes(guest.notesInternes());
        entity.setStatus(guest.status().name());
        entity.setCreatedAt(guest.createdAt());
        entity.setUpdatedAt(guest.updatedAt());
        return entity;
    }
}
