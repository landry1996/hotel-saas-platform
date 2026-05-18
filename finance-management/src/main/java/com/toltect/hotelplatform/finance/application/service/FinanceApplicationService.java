package com.toltect.hotelplatform.finance.application.service;

import com.toltect.hotelplatform.billing.domain.model.AccountingJournalEntry;
import com.toltect.hotelplatform.finance.application.command.CreateLedgerAccountCommand;
import com.toltect.hotelplatform.finance.application.command.OpenAccountingPeriodCommand;
import com.toltect.hotelplatform.finance.domain.model.*;
import com.toltect.hotelplatform.finance.domain.port.in.FinanceQueryUseCase;
import com.toltect.hotelplatform.finance.domain.port.in.ManageAccountingPeriodUseCase;
import com.toltect.hotelplatform.finance.domain.port.in.ManageChartOfAccountsUseCase;
import com.toltect.hotelplatform.finance.application.mapper.FinanceMapper;
import com.toltect.hotelplatform.finance.domain.port.out.*;
import com.toltect.hotelplatform.shared.kernel.exception.ConflictException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class FinanceApplicationService implements ManageChartOfAccountsUseCase, ManageAccountingPeriodUseCase, FinanceQueryUseCase {
    private final SaveLedgerAccountPort saveLedgerAccountPort;
    private final LoadLedgerAccountPort loadLedgerAccountPort;
    private final SaveAccountingPeriodPort saveAccountingPeriodPort;
    private final LoadAccountingPeriodPort loadAccountingPeriodPort;
    private final LoadAccountingJournalPort loadAccountingJournalPort;
    private final FinanceMapper financeMapper;

    public FinanceApplicationService(SaveLedgerAccountPort saveLedgerAccountPort,
                                     LoadLedgerAccountPort loadLedgerAccountPort,
                                     SaveAccountingPeriodPort saveAccountingPeriodPort,
                                     LoadAccountingPeriodPort loadAccountingPeriodPort,
                                     LoadAccountingJournalPort loadAccountingJournalPort,
                                     FinanceMapper financeMapper) {
        this.saveLedgerAccountPort = saveLedgerAccountPort;
        this.loadLedgerAccountPort = loadLedgerAccountPort;
        this.saveAccountingPeriodPort = saveAccountingPeriodPort;
        this.loadAccountingPeriodPort = loadAccountingPeriodPort;
        this.loadAccountingJournalPort = loadAccountingJournalPort;
        this.financeMapper = financeMapper;
    }

    @Override
    public GeneralLedgerAccount createAccount(CreateLedgerAccountCommand command) {
        boolean exists = loadLedgerAccountPort.loadAll().stream().anyMatch(a -> a.code().equalsIgnoreCase(command.code()));
        if (exists) throw new ConflictException("Ledger account code already exists");
        OffsetDateTime now = OffsetDateTime.now();
        return saveLedgerAccountPort.save(new GeneralLedgerAccount(UUID.randomUUID(), command.code(), command.name(), command.type(), command.reconcilable(), true, now, now));
    }

    @Override
    public List<GeneralLedgerAccount> listAccounts() {
        return loadLedgerAccountPort.loadAll();
    }

    @Override
    public AccountingPeriod openPeriod(OpenAccountingPeriodCommand command) {
        if (command.endDate().isBefore(command.startDate())) throw new ConflictException("Accounting period endDate must be >= startDate");
        boolean overlaps = loadAccountingPeriodPort.loadAll().stream().anyMatch(p -> p.status() == AccountingPeriodStatus.OPEN && !(command.endDate().isBefore(p.startDate()) || command.startDate().isAfter(p.endDate())));
        if (overlaps) throw new ConflictException("Another open accounting period overlaps the requested range");
        OffsetDateTime now = OffsetDateTime.now();
        return saveAccountingPeriodPort.save(new AccountingPeriod(UUID.randomUUID(), command.code(), command.startDate(), command.endDate(), AccountingPeriodStatus.OPEN, now, now));
    }

    @Override
    public List<AccountingPeriod> listPeriods() {
        return loadAccountingPeriodPort.loadAll();
    }

    @Override
    @Transactional(readOnly = true)
    public TrialBalance generateTrialBalance(LocalDate fromDate, LocalDate toDate) {
        List<AccountingJournalEntry> entries = loadAccountingJournalPort.loadBetween(fromDate, toDate);
        Map<String, Aggregate> aggregates = new LinkedHashMap<>();
        for (AccountingJournalEntry entry : entries) {
            Aggregate agg = aggregates.computeIfAbsent(entry.journalCode(), key -> new Aggregate());
            agg.debit = agg.debit.add(entry.totalDebit());
            agg.credit = agg.credit.add(entry.totalCredit());
        }
        List<TrialBalanceLine> lines = new ArrayList<>();
        aggregates.forEach((code, agg) -> lines.add(new TrialBalanceLine(code, code, agg.debit, agg.credit, agg.debit.subtract(agg.credit))));
        lines.sort(Comparator.comparing(TrialBalanceLine::accountCode));
        return financeMapper.withTenant(new TrialBalance(null, fromDate, toDate, lines));
    }

    private static class Aggregate { BigDecimal debit = BigDecimal.ZERO; BigDecimal credit = BigDecimal.ZERO; }
}
