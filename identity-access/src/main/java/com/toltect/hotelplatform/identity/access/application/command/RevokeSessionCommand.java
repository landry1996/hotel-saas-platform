package com.toltect.hotelplatform.identity.access.application.command;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RevokeSessionCommand(@NotNull UUID sessionId, String reason) {}
