package com.toltect.hotelplatform.guest.application.command;

import jakarta.validation.constraints.NotBlank;

public record UpdateGuestCommand(
        @NotBlank String nom,
        String prenom,
        String email,
        String telephone,
        String nationalite,
        String pieceIdentiteType,
        String pieceIdentiteNumero,
        String preferenceLangue,
        String notesInternes
) {}
