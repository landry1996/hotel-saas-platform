package com.toltect.hotelplatform.concierge.application.command;

import com.toltect.hotelplatform.concierge.domain.model.ConciergeRequestType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateConciergeRequestCommand(
        @NotNull UUID guestId,
        @NotNull ConciergeRequestType type,
        @NotBlank String details
) {}
