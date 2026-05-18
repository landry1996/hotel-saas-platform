package com.toltect.hotelplatform.property.application.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateHotelGroupCommand(
        @NotBlank @Pattern(regexp = "[a-z0-9-]{3,60}") String code,
        @NotBlank @Size(max = 200) String name,
        @NotBlank @Size(min = 2, max = 2) String hqCountryCode
) {}
