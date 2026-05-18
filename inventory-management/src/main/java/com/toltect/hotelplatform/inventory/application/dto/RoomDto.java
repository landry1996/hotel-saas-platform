package com.toltect.hotelplatform.inventory.application.dto;

import com.toltect.hotelplatform.inventory.domain.model.RoomStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record RoomDto(
        UUID id,
        UUID roomTypeId,
        String numeroChambre,
        Integer etage,
        String aile,
        RoomStatus statut,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
