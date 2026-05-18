package com.toltect.hotelplatform.guest.application.mapper;

import com.toltect.hotelplatform.guest.application.dto.GuestDto;
import com.toltect.hotelplatform.guest.domain.model.Guest;

public final class GuestMapper {
    private GuestMapper() {}

    public static GuestDto toDto(Guest guest) {
        return new GuestDto(
                guest.id(),
                guest.nom(),
                guest.prenom(),
                guest.email(),
                guest.telephone(),
                guest.nationalite(),
                guest.pieceIdentiteType(),
                guest.pieceIdentiteNumero(),
                guest.preferenceLangue(),
                guest.notesInternes(),
                guest.status(),
                guest.createdAt(),
                guest.updatedAt()
        );
    }
}
