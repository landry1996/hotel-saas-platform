package com.toltect.hotelplatform.identity.application.command;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PlatformLoginCommand(
        @Email String email,
        @NotBlank String password,
        @NotBlank String tenantCode
) {
}
