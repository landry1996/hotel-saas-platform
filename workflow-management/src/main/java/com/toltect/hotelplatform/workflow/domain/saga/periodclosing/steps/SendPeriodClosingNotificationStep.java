package com.toltect.hotelplatform.workflow.domain.saga.periodclosing.steps;

import com.toltect.hotelplatform.notification.domain.model.NotificationChannel;
import com.toltect.hotelplatform.notification.domain.model.NotificationOutboxMessage;
import com.toltect.hotelplatform.notification.domain.model.NotificationOutboxStatus;
import com.toltect.hotelplatform.notification.domain.port.out.SaveNotificationOutboxPort;
import com.toltect.hotelplatform.workflow.domain.saga.SagaStep;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Component
public class SendPeriodClosingNotificationStep implements SagaStep {

    private final SaveNotificationOutboxPort saveNotificationOutboxPort;

    public SendPeriodClosingNotificationStep(SaveNotificationOutboxPort saveNotificationOutboxPort) {
        this.saveNotificationOutboxPort = saveNotificationOutboxPort;
    }

    @Override
    public String name() { return "SEND_PERIOD_CLOSING_NOTIFICATION"; }

    @Override
    public void execute(Map<String, String> context) {
        String recipient = context.getOrDefault("financeTeamEmail", context.get("requestedBy"));
        String periodId = context.get("periodId");
        String debit = context.getOrDefault("trialBalanceTotalDebit", "N/A");
        String credit = context.getOrDefault("trialBalanceTotalCredit", "N/A");

        OffsetDateTime now = OffsetDateTime.now();
        var message = new NotificationOutboxMessage(
                UUID.randomUUID(), null,
                "PERIOD_CLOSING_COMPLETED",
                NotificationChannel.EMAIL,
                recipient,
                "Accounting Period Closing Completed",
                "Period " + periodId + " has been successfully closed. Total Debit: " + debit + " / Total Credit: " + credit,
                context.getOrDefault("tenantCode", "default"),
                0, now, NotificationOutboxStatus.PENDING, null, now, now
        );
        saveNotificationOutboxPort.save(message);
    }

    @Override
    public void compensate(Map<String, String> context) {}
}
