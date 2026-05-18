package com.toltect.hotelplatform.workflow.domain.saga.cancellation.steps;

import com.toltect.hotelplatform.audit.domain.model.AuditLogEntry;
import com.toltect.hotelplatform.audit.domain.port.out.SaveAuditLogPort;
import com.toltect.hotelplatform.workflow.domain.saga.SagaStep;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Component
public class AuditCancellationStep implements SagaStep {

    private final SaveAuditLogPort saveAuditLogPort;

    public AuditCancellationStep(SaveAuditLogPort saveAuditLogPort) {
        this.saveAuditLogPort = saveAuditLogPort;
    }

    @Override
    public String name() { return "AUDIT_CANCELLATION"; }

    @Override
    public void execute(Map<String, String> context) {
        OffsetDateTime now = OffsetDateTime.now();
        saveAuditLogPort.save(new AuditLogEntry(
                UUID.randomUUID(), now,
                "SAGA", "BOOKING_CANCELLATION_SAGA",
                "RESERVATION_CANCELLED",
                "Reservation", context.get("reservationId"),
                null, "BOOKING_CANCELLATION_SAGA_COMPLETED",
                context.getOrDefault("tenantCode", "default"),
                context.getOrDefault("sagaId", ""),
                null, "SUCCESS", now
        ));
    }

    @Override
    public void compensate(Map<String, String> context) {
        // Audit is append-only — write a compensation record rather than removing the original
        OffsetDateTime now = OffsetDateTime.now();
        saveAuditLogPort.save(new AuditLogEntry(
                UUID.randomUUID(), now,
                "SAGA", "BOOKING_CANCELLATION_SAGA",
                "RESERVATION_CANCELLED_COMPENSATED",
                "Reservation", context.get("reservationId"),
                "BOOKING_CANCELLATION_SAGA_COMPLETED", "SAGA_COMPENSATION_IN_PROGRESS",
                context.getOrDefault("tenantCode", "default"),
                context.getOrDefault("sagaId", ""),
                null, "COMPENSATED", now));
    }
}
