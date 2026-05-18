package com.toltect.hotelplatform.workflow.domain.saga.checkin.steps;

import com.toltect.hotelplatform.audit.domain.model.AuditLogEntry;
import com.toltect.hotelplatform.audit.domain.port.out.SaveAuditLogPort;
import com.toltect.hotelplatform.workflow.domain.saga.SagaStep;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Component
public class AuditCheckInStep implements SagaStep {

    private final SaveAuditLogPort saveAuditLogPort;

    public AuditCheckInStep(SaveAuditLogPort saveAuditLogPort) {
        this.saveAuditLogPort = saveAuditLogPort;
    }

    @Override
    public String name() { return "AUDIT_CHECK_IN"; }

    @Override
    public void execute(Map<String, String> context) {
        OffsetDateTime now = OffsetDateTime.now();
        saveAuditLogPort.save(new AuditLogEntry(
                UUID.randomUUID(), now,
                "SAGA", "CHECK_IN_SAGA",
                "GUEST_CHECKED_IN",
                "Reservation", context.get("reservationId"),
                null, "CHECK_IN_SAGA_COMPLETED",
                context.getOrDefault("tenantCode", "default"),
                context.getOrDefault("sagaId", ""),
                null, "SUCCESS", now
        ));
    }

    @Override
    public void compensate(Map<String, String> context) {
        OffsetDateTime now = OffsetDateTime.now();
        saveAuditLogPort.save(new AuditLogEntry(
                UUID.randomUUID(), now,
                "SAGA", "CHECK_IN_SAGA",
                "GUEST_CHECKED_IN_COMPENSATED",
                "Reservation", context.get("reservationId"),
                "CHECK_IN_SAGA_COMPLETED", null,
                context.getOrDefault("tenantCode", "default"),
                context.getOrDefault("sagaId", ""),
                null, "COMPENSATED", now
        ));
    }
}
