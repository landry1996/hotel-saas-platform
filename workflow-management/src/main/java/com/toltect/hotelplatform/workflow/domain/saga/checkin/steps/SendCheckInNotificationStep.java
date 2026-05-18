package com.toltect.hotelplatform.workflow.domain.saga.checkin.steps;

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
public class SendCheckInNotificationStep implements SagaStep {

    private final SaveNotificationOutboxPort saveNotificationOutboxPort;

    public SendCheckInNotificationStep(SaveNotificationOutboxPort saveNotificationOutboxPort) {
        this.saveNotificationOutboxPort = saveNotificationOutboxPort;
    }

    @Override
    public String name() { return "SEND_CHECKIN_NOTIFICATION"; }

    @Override
    public void execute(Map<String, String> context) {
        String recipient = context.getOrDefault("guestEmail", context.get("guestId"));
        String reservationId = context.get("reservationId");

        OffsetDateTime now = OffsetDateTime.now();
        var message = new NotificationOutboxMessage(
                UUID.randomUUID(),
                null,
                "GUEST_CHECKED_IN",
                NotificationChannel.EMAIL,
                recipient,
                "Your check-in is confirmed",
                "Dear Guest, your check-in for reservation " + reservationId + " has been confirmed. Welcome!",
                context.getOrDefault("tenantCode", "default"),
                0,
                now,
                NotificationOutboxStatus.PENDING,
                null,
                now,
                now
        );
        var saved = saveNotificationOutboxPort.save(message);
        context.put("notificationId", saved.id().toString());
    }

    @Override
    public void compensate(Map<String, String> context) {
        // Notification cannot be unsent; no-op
    }
}
