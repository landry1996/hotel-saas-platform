package com.toltect.hotelplatform.finance.application.command;

import com.toltect.hotelplatform.finance.domain.model.LedgerAccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateLedgerAccountCommand(
        @NotBlank String code,
        @NotBlank String name,
        @NotNull LedgerAccountType type,
        boolean reconcilable
) {}
