package com.toltect.hotelplatform.serviceops.application.command;

import com.toltect.hotelplatform.serviceops.domain.model.ServiceRequestType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateServiceRequestCommand(
        @NotNull UUID guestId,
        @NotBlank String roomNumber,
        @NotNull ServiceRequestType type,
        String notes
) {}
