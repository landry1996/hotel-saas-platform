package com.toltect.hotelplatform.loyalty.application.command;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record EnrollGuestCommand(@NotNull UUID guestId) {}
