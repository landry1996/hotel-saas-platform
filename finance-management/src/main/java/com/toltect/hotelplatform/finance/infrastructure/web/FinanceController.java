package com.toltect.hotelplatform.finance.infrastructure.web;

import com.toltect.hotelplatform.finance.application.command.CreateLedgerAccountCommand;
import com.toltect.hotelplatform.finance.application.command.OpenAccountingPeriodCommand;
import com.toltect.hotelplatform.finance.application.mapper.FinanceMapper;
import com.toltect.hotelplatform.finance.domain.port.in.*;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/finance")
public class FinanceController {
    private final ManageChartOfAccountsUseCase chartOfAccountsUseCase;
    private final ManageAccountingPeriodUseCase accountingPeriodUseCase;
    private final FinanceQueryUseCase financeQueryUseCase;
    private final FinanceMapper mapper;

    public FinanceController(ManageChartOfAccountsUseCase chartOfAccountsUseCase,
                             ManageAccountingPeriodUseCase accountingPeriodUseCase,
                             FinanceQueryUseCase financeQueryUseCase,
                             FinanceMapper mapper) {
        this.chartOfAccountsUseCase = chartOfAccountsUseCase;
        this.accountingPeriodUseCase = accountingPeriodUseCase;
        this.financeQueryUseCase = financeQueryUseCase;
        this.mapper = mapper;
    }

    @PostMapping("/ledger-accounts")
    public Object createAccount(@Valid @RequestBody CreateLedgerAccountCommand command) {
        return mapper.toDto(chartOfAccountsUseCase.createAccount(command));
    }

    @GetMapping("/ledger-accounts")
    public Object listAccounts() {
        return chartOfAccountsUseCase.listAccounts().stream().map(mapper::toDto).toList();
    }

    @PostMapping("/periods")
    public Object openPeriod(@Valid @RequestBody OpenAccountingPeriodCommand command) {
        return mapper.toDto(accountingPeriodUseCase.openPeriod(command));
    }

    @GetMapping("/periods")
    public Object listPeriods() {
        return accountingPeriodUseCase.listPeriods().stream().map(mapper::toDto).toList();
    }

    @GetMapping("/trial-balance")
    public Object generateTrialBalance(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return mapper.toDto(financeQueryUseCase.generateTrialBalance(fromDate, toDate));
    }
}
