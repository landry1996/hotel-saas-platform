package com.toltect.hotelplatform.property.application.command;

import jakarta.validation.constraints.*;

import java.util.UUID;

public record RegisterPropertyCommand(
        UUID groupId,
        @NotNull UUID tenantId,
        @NotBlank @Pattern(regexp = "[A-Z0-9_-]{3,60}") String propertyCode,
        @NotBlank @Size(max = 200) String name,
        @NotBlank @Size(min = 2, max = 2) String countryCode,
        @NotBlank @Size(max = 100) String city,
        @Min(0) @Max(5) int starRating,
        @NotBlank String timezone
) {}
