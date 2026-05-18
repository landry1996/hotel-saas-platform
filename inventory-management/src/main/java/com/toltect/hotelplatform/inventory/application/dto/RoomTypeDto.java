package com.toltect.hotelplatform.inventory.application.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record RoomTypeDto(
        UUID id,
        String codeType,
        String libelleType,
        int capaciteAdultes,
        int capaciteEnfants,
        BigDecimal prixBase,
        String deviseBase,
        boolean actif,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
