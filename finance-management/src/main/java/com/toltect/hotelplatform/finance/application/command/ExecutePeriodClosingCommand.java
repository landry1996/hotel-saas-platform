package com.toltect.hotelplatform.finance.application.command;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ExecutePeriodClosingCommand(@NotNull UUID tenantId, @NotNull UUID closingJobId) {}
