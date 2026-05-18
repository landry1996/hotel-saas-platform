package com.toltect.hotelplatform.finance.application.mapper;

import com.toltect.hotelplatform.finance.application.dto.*;
import com.toltect.hotelplatform.finance.domain.model.*;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FinanceMapper {
    public GeneralLedgerAccountDto toDto(GeneralLedgerAccount account) {
        return new GeneralLedgerAccountDto(account.id(), account.code(), account.name(), account.type(), account.reconcilable(), account.active());
    }
    public AccountingPeriodDto toDto(AccountingPeriod period) {
        return new AccountingPeriodDto(period.id(), period.code(), period.startDate(), period.endDate(), period.status());
    }
    public TrialBalanceDto toDto(TrialBalance balance) {
        return new TrialBalanceDto(balance.tenantCode(), balance.fromDate(), balance.toDate(), balance.lines().stream().map(this::toDto).toList());
    }
    public TrialBalanceLineDto toDto(TrialBalanceLine line) {
        return new TrialBalanceLineDto(line.accountCode(), line.accountName(), line.debit(), line.credit(), line.balance());
    }
    public TrialBalance withTenant(TrialBalance balance) {
        return new TrialBalance(TenantContextHolder.getTenantCode(), balance.fromDate(), balance.toDate(), balance.lines());
    }
}
