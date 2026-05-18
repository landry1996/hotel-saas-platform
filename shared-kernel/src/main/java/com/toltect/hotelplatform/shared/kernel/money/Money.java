package com.toltect.hotelplatform.shared.kernel.money;

import java.math.BigDecimal;
import java.util.Currency;

public record Money(BigDecimal amount, Currency currency) {
}
