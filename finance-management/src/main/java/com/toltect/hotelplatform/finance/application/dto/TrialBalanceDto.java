package com.toltect.hotelplatform.finance.application.dto;

import java.time.LocalDate;
import java.util.List;

public record TrialBalanceDto(String tenantCode, LocalDate fromDate, LocalDate toDate, List<TrialBalanceLineDto> lines) {}
