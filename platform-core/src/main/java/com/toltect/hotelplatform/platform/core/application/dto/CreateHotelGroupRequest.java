package com.toltect.hotelplatform.platform.core.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateHotelGroupRequest(
        @NotBlank @Size(max = 60) @Pattern(regexp = "[a-z0-9-]+") String code,
        @NotBlank @Size(max = 200) String name,
        @NotBlank @Size(min = 2, max = 2) String hqCountryCode
) {}
