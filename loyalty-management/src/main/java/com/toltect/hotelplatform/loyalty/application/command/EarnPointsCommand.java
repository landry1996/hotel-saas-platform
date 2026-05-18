package com.toltect.hotelplatform.loyalty.application.command;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.UUID;

public record EarnPointsCommand(
        @NotNull UUID guestId,
        @Positive int points,
        String referenceId,
        String description
) {}
