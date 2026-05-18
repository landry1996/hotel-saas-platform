package com.toltect.hotelplatform.billing.application.command;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record IssueInvoiceCommand(
        @NotNull UUID stayId,
        @NotNull @DecimalMin("0.00") BigDecimal amountHt,
        @NotBlank String currency
) {
}
