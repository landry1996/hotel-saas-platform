package com.toltect.hotelplatform.identity.access.application.command;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record StartTotpEnrollmentCommand(@NotNull UUID userId, String email) {}
