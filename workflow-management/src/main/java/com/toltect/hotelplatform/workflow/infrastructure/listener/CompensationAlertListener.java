package com.toltect.hotelplatform.workflow.infrastructure.listener;

import com.toltect.hotelplatform.audit.domain.model.AuditLogEntry;
import com.toltect.hotelplatform.audit.domain.port.out.SaveAuditLogPort;
import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.model.NotificationOutboxMessage;
import com.toltect.hotelplatform.notification.domain.model.NotificationOutboxStatus;
import com.toltect.hotelplatform.notification.domain.port.out.SaveNotificationOutboxPort;
import com.toltect.hotelplatform.workflow.domain.event.SagaCompensationRequiredEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Receives SagaCompensationRequiredEvent and:
 *  1. Pushes an ops alert via the notification outbox (EMAIL channel to the ops team)
 *  2. Writes an audit trail entry for compliance/traceability
 */
@Component
public class CompensationAlertListener {

    private static final Logger log = LoggerFactory.getLogger(CompensationAlertListener.class);
    private static final String OPS_EMAIL = "ops-alerts@hotelplatform.internal";

    private final SaveNotificationOutboxPort saveNotificationOutboxPort;
    private final SaveAuditLogPort saveAuditLogPort;

    public CompensationAlertListener(SaveNotificationOutboxPort saveNotificationOutboxPort,
                                     SaveAuditLogPort saveAuditLogPort) {
        this.saveNotificationOutboxPort = saveNotificationOutboxPort;
        this.saveAuditLogPort = saveAuditLogPort;
    }

    @Async
    @EventListener
    public void onCompensationRequired(SagaCompensationRequiredEvent event) {
        log.warn("[SAGA-COMPENSATION] Manual intervention required — saga={} type={} step={} reason={}",
                event.sagaId(), event.sagaType(), event.stepName(), event.reason());

        String tenantCode = event.contextSnapshot().getOrDefault("tenantCode", "default");
        OffsetDateTime now = OffsetDateTime.now();

        String subject = "[ACTION REQUIRED] Saga compensation — " + event.sagaType() + " / " + event.stepName();
        String content = """
                A saga compensation step could not be executed automatically and requires manual intervention.

                Saga ID       : %s
                Saga Type     : %s
                Correlation ID: %s
                Step          : %s
                Reason        : %s
                Tenant        : %s
                Occurred At   : %s

                Please review the saga state and take the necessary corrective action.
                """.formatted(
                event.sagaId(), event.sagaType(), event.correlationId(),
                event.stepName(), event.reason(), tenantCode, event.occurredAt());

        saveNotificationOutboxPort.save(new NotificationOutboxMessage(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "SAGA_COMPENSATION_REQUIRED",
                NotificationChannel.EMAIL,
                OPS_EMAIL,
                subject,
                content,
                tenantCode,
                0,
                now,
                NotificationOutboxStatus.PENDING,
                null,
                now,
                now
        ));

        saveAuditLogPort.save(new AuditLogEntry(
                UUID.randomUUID(),
                now,
                "SAGA", event.sagaId().toString(),
                "SAGA_COMPENSATION_REQUIRED",
                "Saga", event.correlationId().toString(),
                null,
                "step=" + event.stepName() + " reason=" + event.reason(),
                tenantCode,
                event.sagaId().toString(),
                null,
                "ALERT_SENT",
                now
        ));
    }
}
