package com.toltect.hotelplatform.guest.application.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterGuestCommand(
        @NotBlank @Size(max = 120) String nom,
        @Size(max = 120) String prenom,
        @Size(max = 180) String email,
        @Size(max = 40) String telephone,
        @Size(max = 80) String nationalite,
        @Size(max = 50) String pieceIdentiteType,
        @Size(max = 80) String pieceIdentiteNumero,
        @Size(max = 10) String preferenceLangue,
        String notesInternes
) {}
