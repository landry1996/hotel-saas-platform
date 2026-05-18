package com.toltect.hotelplatform.finance.domain.model;

import java.math.BigDecimal;

public record TrialBalanceLine(
        String accountCode,
        String accountName,
        BigDecimal debit,
        BigDecimal credit,
        BigDecimal balance
) {}
