package com.toltect.hotelplatform.identity.infrastructure.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PlatformLoginRequest(
        @Email String email,
        @NotBlank String password,
        @NotBlank String tenantCode
) {
}
