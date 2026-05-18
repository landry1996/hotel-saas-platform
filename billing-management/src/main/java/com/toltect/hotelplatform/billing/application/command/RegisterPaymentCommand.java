package com.toltect.hotelplatform.billing.application.command;

import com.toltect.hotelplatform.billing.domain.model.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record RegisterPaymentCommand(
        @NotNull UUID reservationId,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotBlank String currency,
        @NotNull PaymentMethod method
) {
}
