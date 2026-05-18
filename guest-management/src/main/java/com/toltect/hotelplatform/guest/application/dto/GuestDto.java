package com.toltect.hotelplatform.guest.application.dto;

import com.toltect.hotelplatform.guest.domain.model.GuestStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record GuestDto(
        UUID id,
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
        OffsetDateTime updatedAt
) {}
