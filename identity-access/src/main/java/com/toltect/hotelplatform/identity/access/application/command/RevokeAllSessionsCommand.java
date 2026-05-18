package com.toltect.hotelplatform.identity.access.application.command;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RevokeAllSessionsCommand(@NotNull UUID tenantId, @NotNull UUID userId, String reason) {}
