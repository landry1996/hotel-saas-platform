package com.toltect.hotelplatform.finance.domain.model;

import java.time.LocalDate;
import java.util.List;

public record TrialBalance(
        String tenantCode,
        LocalDate fromDate,
        LocalDate toDate,
        List<TrialBalanceLine> lines
) {}
