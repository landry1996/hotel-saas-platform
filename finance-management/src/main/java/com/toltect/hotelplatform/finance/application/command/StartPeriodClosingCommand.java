package com.toltect.hotelplatform.finance.application.command;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record StartPeriodClosingCommand(@NotNull UUID tenantId, @NotNull UUID periodId, @NotNull UUID requestedBy) {}
