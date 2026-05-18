package com.toltect.hotelplatform.identity.access.application.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ConfirmTotpEnrollmentCommand(@NotNull UUID userId, @NotBlank String secret, @NotBlank String code) {}
