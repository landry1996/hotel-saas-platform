package com.toltect.hotelplatform.property.application.command;

import com.toltect.hotelplatform.property.domain.model.OutletType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record AddOutletCommand(
        @NotNull UUID propertyId,
        @NotBlank @Size(max = 200) String name,
        @NotNull OutletType type,
        Integer capacity
) {}
