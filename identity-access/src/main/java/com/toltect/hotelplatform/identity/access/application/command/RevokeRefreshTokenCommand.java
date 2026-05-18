package com.toltect.hotelplatform.identity.access.application.command;

import jakarta.validation.constraints.NotBlank;

public record RevokeRefreshTokenCommand(@NotBlank String refreshToken, String reason) {
}
