package com.toltect.hotelplatform.billing.application.command;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record AddInvoiceLineCommand(
        @NotNull UUID invoiceId,
        @NotBlank String lineCode,
        @NotBlank String label,
        @NotNull @DecimalMin(value = "0.0001") BigDecimal quantity,
        @NotNull @DecimalMin(value = "0.00") BigDecimal unitPrice,
        @NotNull @DecimalMin(value = "0.00") BigDecimal taxRate
) {
}
