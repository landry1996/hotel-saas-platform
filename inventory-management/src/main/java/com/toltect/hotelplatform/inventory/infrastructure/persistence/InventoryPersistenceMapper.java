package com.toltect.hotelplatform.inventory.infrastructure.persistence;

import com.toltect.hotelplatform.inventory.domain.model.Room;
import com.toltect.hotelplatform.inventory.domain.model.RoomStatus;
import com.toltect.hotelplatform.inventory.domain.model.RoomType;
import com.toltect.hotelplatform.inventory.infrastructure.persistence.entity.ChambreJpaEntity;
import com.toltect.hotelplatform.inventory.infrastructure.persistence.entity.TypeChambreJpaEntity;

public final class InventoryPersistenceMapper {
    private InventoryPersistenceMapper() {}

    public static RoomType toDomain(TypeChambreJpaEntity entity) {
        return new RoomType(entity.getId(), entity.getCodeType(), entity.getLibelleType(), entity.getCapaciteAdultes(), entity.getCapaciteEnfants(),
                entity.getPrixBase(), entity.getDeviseBase(), entity.isActif(), entity.getCreatedAt(), entity.getUpdatedAt());
    }

    public static TypeChambreJpaEntity toEntity(RoomType roomType) {
        TypeChambreJpaEntity entity = new TypeChambreJpaEntity();
        entity.setId(roomType.id());
        entity.setCodeType(roomType.codeType());
        entity.setLibelleType(roomType.libelleType());
        entity.setCapaciteAdultes(roomType.capaciteAdultes());
        entity.setCapaciteEnfants(roomType.capaciteEnfants());
        entity.setPrixBase(roomType.prixBase());
        entity.setDeviseBase(roomType.deviseBase());
        entity.setActif(roomType.actif());
        entity.setCreatedAt(roomType.createdAt());
        entity.setUpdatedAt(roomType.updatedAt());
        return entity;
    }

    public static Room toDomain(ChambreJpaEntity entity) {
        return new Room(entity.getId(), entity.getTypeChambre().getId(), entity.getNumeroChambre(), entity.getEtage(), entity.getAile(),
                RoomStatus.valueOf(entity.getStatut()), entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
