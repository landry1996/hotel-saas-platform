package com.toltect.hotelplatform.finance.infrastructure.strategy;

import com.toltect.hotelplatform.finance.domain.model.AccountingPeriod;
import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodCloseJob;
import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodCloseStatus;
import com.toltect.hotelplatform.finance.domain.model.AccountingPeriodStatus;
import com.toltect.hotelplatform.finance.domain.port.out.LoadAccountingPeriodPort;
import com.toltect.hotelplatform.finance.domain.port.out.SaveAccountingPeriodPort;
import com.toltect.hotelplatform.finance.domain.strategy.ClosingStepStrategy;

import java.time.Instant;
import java.time.OffsetDateTime;

public class MarkPeriodClosedStepStrategy implements ClosingStepStrategy {
    private final LoadAccountingPeriodPort loadPort;
    private final SaveAccountingPeriodPort savePort;

    public MarkPeriodClosedStepStrategy(LoadAccountingPeriodPort loadPort, SaveAccountingPeriodPort savePort) {
        this.loadPort = loadPort;
        this.savePort = savePort;
    }

    @Override
    public AccountingPeriodCloseJob apply(AccountingPeriodCloseJob job) {
        loadPort.loadById(job.periodId()).ifPresent(period -> {
            AccountingPeriod closed = new AccountingPeriod(
                    period.id(), period.code(), period.startDate(), period.endDate(),
                    AccountingPeriodStatus.CLOSED, period.createdAt(), OffsetDateTime.now());
            savePort.save(closed);
        });
        return new AccountingPeriodCloseJob(job.id(), job.periodId(), AccountingPeriodCloseStatus.CLOSED,
                job.startedAt(), Instant.now(), job.requestedBy(), null, job.version());
    }
}
