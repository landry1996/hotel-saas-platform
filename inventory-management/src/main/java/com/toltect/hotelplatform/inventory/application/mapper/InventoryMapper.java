package com.toltect.hotelplatform.inventory.application.mapper;

import com.toltect.hotelplatform.inventory.application.dto.RoomDto;
import com.toltect.hotelplatform.inventory.application.dto.RoomTypeDto;
import com.toltect.hotelplatform.inventory.domain.model.Room;
import com.toltect.hotelplatform.inventory.domain.model.RoomType;

public final class InventoryMapper {
    private InventoryMapper() {}

    public static RoomTypeDto toDto(RoomType roomType) {
        return new RoomTypeDto(roomType.id(), roomType.codeType(), roomType.libelleType(), roomType.capaciteAdultes(),
                roomType.capaciteEnfants(), roomType.prixBase(), roomType.deviseBase(), roomType.actif(), roomType.createdAt(), roomType.updatedAt());
    }

    public static RoomDto toDto(Room room) {
        return new RoomDto(room.id(), room.roomTypeId(), room.numeroChambre(), room.etage(), room.aile(), room.statut(), room.createdAt(), room.updatedAt());
    }
}
