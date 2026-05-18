package com.toltect.hotelplatform.workflow.domain.saga.periodclosing.steps;

import com.toltect.hotelplatform.audit.domain.model.AuditLogEntry;
import com.toltect.hotelplatform.audit.domain.port.out.SaveAuditLogPort;
import com.toltect.hotelplatform.workflow.domain.saga.SagaStep;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Component
public class AuditPeriodClosingStep implements SagaStep {

    private final SaveAuditLogPort saveAuditLogPort;

    public AuditPeriodClosingStep(SaveAuditLogPort saveAuditLogPort) {
        this.saveAuditLogPort = saveAuditLogPort;
    }

    @Override
    public String name() { return "AUDIT_PERIOD_CLOSING"; }

    @Override
    public void execute(Map<String, String> context) {
        OffsetDateTime now = OffsetDateTime.now();
        saveAuditLogPort.save(new AuditLogEntry(
                UUID.randomUUID(), now,
                "SAGA", "PERIOD_CLOSING_SAGA",
                "ACCOUNTING_PERIOD_CLOSED",
                "AccountingPeriod", context.get("periodId"),
                null, context.getOrDefault("closingFinalStatus", "COMPLETED"),
                context.getOrDefault("tenantCode", "default"),
                context.getOrDefault("sagaId", ""),
                null, "SUCCESS", now
        ));
    }

    @Override
    public void compensate(Map<String, String> context) {}
}
