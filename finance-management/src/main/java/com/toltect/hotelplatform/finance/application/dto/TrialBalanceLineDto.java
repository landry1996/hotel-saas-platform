package com.toltect.hotelplatform.finance.application.dto;

import java.math.BigDecimal;

public record TrialBalanceLineDto(String accountCode, String accountName, BigDecimal debit, BigDecimal credit, BigDecimal balance) {}
