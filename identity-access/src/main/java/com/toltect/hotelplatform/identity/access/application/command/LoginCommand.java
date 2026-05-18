package com.toltect.hotelplatform.identity.access.application.command;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginCommand(@Email String email, @NotBlank String password, String tenantCode) {
}
