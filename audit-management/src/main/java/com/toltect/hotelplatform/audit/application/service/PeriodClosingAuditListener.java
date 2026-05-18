package com.toltect.hotelplatform.audit.application.service;

import com.toltect.hotelplatform.finance.domain.event.PeriodClosingExecutedEvent;
import com.toltect.hotelplatform.finance.domain.event.PeriodClosingStartedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PeriodClosingAuditListener {
    private final AuditApplicationService auditApplicationService;


    @EventListener
    public void onStarted(PeriodClosingStartedEvent event) {
        auditApplicationService.log("PERIOD_CLOSING_STARTED", "ACCOUNTING_PERIOD_CLOSE_JOB", event.closingJobId().toString(),
                "tenant=" + event.tenantId() + ",period=" + event.periodId());
    }

    @EventListener
    public void onExecuted(PeriodClosingExecutedEvent event) {
        auditApplicationService.log("PERIOD_CLOSING_EXECUTED", "ACCOUNTING_PERIOD_CLOSE_JOB", event.closingJobId().toString(),
                "tenant=" + event.tenantId() + ",period=" + event.periodId());
    }
}
