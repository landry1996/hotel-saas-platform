package com.toltect.hotelplatform.finance.infrastructure.strategy;

import com.toltect.hotelplatform.finance.domain.model.AccountingPeriod;
import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodCloseJob;
import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodCloseStatus;
import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodStatus;
import com.toltect.hotelplatform.finance.domain.port.out.LoadAccountingPeriodPort;
import com.toltect.hotelplatform.finance.domain.port.out.SaveAccountingPeriodPort;
import com.toltect.hotelplatform.finance.domain.strategy.ClosingStepStrategy;

import java.time.OffsetDateTime;

public class LockAccountingPeriodStepStrategy implements ClosingStepStrategy {
    private final LoadAccountingPeriodPort loadPort;
    private final SaveAccountingPeriodPort savePort;

    public LockAccountingPeriodStepStrategy(LoadAccountingPeriodPort loadPort, SaveAccountingPeriodPort savePort) {
        this.loadPort = loadPort;
        this.savePort = savePort;
    }

    @Override
    public AccountingPeriodCloseJob apply(AccountingPeriodCloseJob job) {
        loadPort.loadById(job.periodId()).ifPresent(period -> {
            AccountingPeriod locked = new AccountingPeriod(
                    period.id(), period.code(), period.startDate(), period.endDate(),
                    AccountingPeriodStatus.LOCKED, period.createdAt(), OffsetDateTime.now());
            savePort.save(locked);
        });
        return new AccountingPeriodCloseJob(job.id(), job.periodId(), AccountingPeriodCloseStatus.LOCKED,
                job.startedAt(), null, job.requestedBy(), null, job.version());
    }
}
