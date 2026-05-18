package com.toltect.hotelplatform.identity.access.application.command;

import jakarta.validation.constraints.NotBlank;

public record RefreshAccessTokenCommand(@NotBlank String refreshToken) {
}
