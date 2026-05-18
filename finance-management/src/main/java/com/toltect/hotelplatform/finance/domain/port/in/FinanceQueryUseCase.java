package com.toltect.hotelplatform.finance.domain.port.in;

import com.toltect.hotelplatform.finance.domain.model.TrialBalance;

import java.time.LocalDate;

public interface FinanceQueryUseCase {
    TrialBalance generateTrialBalance(LocalDate fromDate, LocalDate toDate);
}
