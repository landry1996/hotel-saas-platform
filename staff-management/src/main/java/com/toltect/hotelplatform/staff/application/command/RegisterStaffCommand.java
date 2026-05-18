package com.toltect.hotelplatform.staff.application.command;

import com.toltect.hotelplatform.staff.domain.model.StaffRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegisterStaffCommand(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank @Email String email,
        String phone,
        @NotNull StaffRole role
) {}
