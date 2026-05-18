package com.toltect.hotelplatform.billing.application.command;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record RefundPaymentCommand(
        @NotNull UUID paymentId,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotBlank String reason
) {
}
